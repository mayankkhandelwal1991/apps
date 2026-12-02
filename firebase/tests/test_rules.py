#!/usr/bin/env python3
"""Firestore security-rules tests for UdhaarOS (stdlib only).

Runs against the Firestore emulator (demo-udhaaros project):
    firebase emulators:start --only firestore --project demo-udhaaros
    python3 firebase/tests/test_rules.py

The emulator accepts unsigned ID tokens, which lets us act as different users.
Each test prints PASS/FAIL; exit code is non-zero if any test fails.
"""
import base64, json, os, sys, threading, time, urllib.error, urllib.request, uuid

HOST = os.environ.get("FIRESTORE_EMULATOR_HOST", "127.0.0.1:8080")
PROJECT = "demo-udhaaros"
BASE = f"http://{HOST}/v1/projects/{PROJECT}/databases/(default)/documents"
DOCS = f"projects/{PROJECT}/databases/(default)/documents"


def b64(d):
    return base64.urlsafe_b64encode(json.dumps(d).encode()).rstrip(b"=").decode()


def token(uid):
    now = int(time.time())
    payload = {"iss": f"https://securetoken.google.com/{PROJECT}", "aud": PROJECT, "auth_time": now,
               "user_id": uid, "sub": uid, "iat": now, "exp": now + 3600, "phone_number": "+919876543210",
               "firebase": {"identities": {"phone": ["+919876543210"]}, "sign_in_provider": "phone"}}
    return f"{b64({'alg': 'none', 'typ': 'JWT'})}.{b64(payload)}."


def call(method, url, uid=None, body=None):
    req = urllib.request.Request(url, method=method, data=json.dumps(body).encode() if body is not None else None)
    req.add_header("Content-Type", "application/json")
    if uid == "__admin__":
        req.add_header("Authorization", "Bearer owner")
    elif uid:
        req.add_header("Authorization", "Bearer " + token(uid))
    try:
        with urllib.request.urlopen(req) as r:
            return r.status, json.loads(r.read() or b"{}")
    except urllib.error.HTTPError as e:
        return e.code, json.loads(e.read() or b"{}")


# ---- value encoding -------------------------------------------------------
def enc(v):
    if v is None: return {"nullValue": None}
    if isinstance(v, bool): return {"booleanValue": v}
    if isinstance(v, int): return {"integerValue": str(v)}
    if isinstance(v, float): return {"doubleValue": v}
    if isinstance(v, str): return {"stringValue": v}
    if isinstance(v, Ts): return {"timestampValue": v.iso}
    raise TypeError(v)


class Ts:
    def __init__(self, offset_s=0):
        self.iso = time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime(time.time() + offset_s))


SERVER_TIME = object()
class Inc:
    def __init__(self, n): self.n = n


def write(path, data, update=False, must_exist=None):
    """Build a commit write. Values may be SERVER_TIME or Inc(n) transforms."""
    fields, transforms = {}, []
    for k, v in data.items():
        if v is SERVER_TIME:
            transforms.append({"fieldPath": k, "setToServerValue": "REQUEST_TIME"})
        elif isinstance(v, Inc):
            transforms.append({"fieldPath": k, "increment": {"integerValue": str(v.n)}})
        else:
            fields[k] = enc(v)
    w = {"update": {"name": f"{DOCS}/{path}", "fields": fields}}
    if update:
        w["updateMask"] = {"fieldPaths": [k for k in fields]}
    if transforms:
        w["updateTransforms"] = transforms
    if must_exist is not None:
        w["currentDocument"] = {"exists": must_exist}
    return w


def delete(path):
    return {"delete": f"{DOCS}/{path}"}


def commit(uid, *writes):
    return call("POST", f"{BASE}:commit", uid, {"writes": list(writes)})[0] == 200


def get(uid, path):
    return call("GET", f"{BASE}/{path}", uid)


def fields(uid, path):
    st, body = get("__admin__", path)
    out = {}
    for k, v in body.get("fields", {}).items():
        out[k] = int(v["integerValue"]) if "integerValue" in v else next(iter(v.values()))
    return out


# ---- app-shaped helpers (mirror FirestoreLedgerRepository) -----------------
def profile(uid, **over):
    d = {"ownerName": "Ramesh", "shopName": "Ramesh Kirana", "phone": "+919876543210", "language": "en",
         "updatedAt": SERVER_TIME, "schemaVersion": 1}
    d.update(over)
    return write(f"users/{uid}", d)


def new_customer(uid, cid, **over):
    d = {"name": "Sita Devi", "nameLower": "sita devi", "phone": "9876500001", "address": "", "totalCreditPaise": 0,
         "totalPaymentPaise": 0, "balancePaise": 0, "txnCount": 0, "lastTxnId": "", "archived": False,
         "createdAt": SERVER_TIME, "updatedAt": SERVER_TIME, "lastActivityAt": SERVER_TIME}
    d.update(over)
    return write(f"users/{uid}/customers/{cid}", d)


def txn(uid, tid, cid, typ, amount, reversal_of=None, **over):
    d = {"customerId": cid, "customerName": "Sita Devi", "type": typ, "amountPaise": amount, "note": "rice",
         "occurredAt": Ts(), "createdAt": SERVER_TIME, "reversalOf": reversal_of, "reversedBy": None}
    d.update(over)
    return write(f"users/{uid}/transactions/{tid}", d)


def totals(uid, cid, tid, dc, dp):
    return write(f"users/{uid}/customers/{cid}", {
        "totalCreditPaise": Inc(dc), "totalPaymentPaise": Inc(dp), "balancePaise": Inc(dc - dp), "txnCount": Inc(1),
        "lastTxnId": tid, "lastActivityAt": SERVER_TIME, "updatedAt": SERVER_TIME}, update=True, must_exist=True)


def entry(uid, cid, typ, amount):
    tid = uuid.uuid4().hex
    dc, dp = (amount, 0) if typ == "CREDIT" else (0, amount)
    return tid, commit(uid, txn(uid, tid, cid, typ, amount), totals(uid, cid, tid, dc, dp))


def reverse(uid, cid, orig_tid, typ, amount):
    tid = uuid.uuid4().hex
    dc, dp = (-amount, 0) if typ == "CREDIT" else (0, -amount)
    return tid, commit(uid,
                       txn(uid, tid, cid, typ, amount, reversal_of=orig_tid),
                       write(f"users/{uid}/transactions/{orig_tid}", {"reversedBy": tid}, update=True, must_exist=True),
                       totals(uid, cid, tid, dc, dp))


# ---- tests -----------------------------------------------------------------
RESULTS = []


def check(name, cond):
    RESULTS.append((name, bool(cond)))
    print(("PASS  " if cond else "FAIL  ") + name)


def reset():
    call("DELETE", f"http://{HOST}/emulator/v1/projects/{PROJECT}/databases/(default)/documents")


def main():
    reset()
    A, B = "shopA", "shopB"
    C = "cust1"

    # Profiles & isolation
    check("unauthenticated user cannot read a shop", get(None, f"users/{A}")[0] == 403)
    check("owner can create own profile", commit(A, profile(A)))
    check("profile with invalid language is rejected", not commit(B, profile(B, language="fr")))
    check("profile with unknown extra field is rejected", not commit(B, profile(B, isAdmin=True)))
    check("owner can create profile (B)", commit(B, profile(B)))
    check("owner can read own profile", get(A, f"users/{A}")[0] == 200)
    check("another shop cannot read my profile", get(B, f"users/{A}")[0] == 403)
    check("another shop cannot write my profile", not commit(B, profile(A)))
    check("random top-level collection is denied", not commit(A, write("admin/x", {"a": 1})))

    # Customers
    check("owner can create a customer with zero totals", commit(A, new_customer(A, C)))
    check("customer created with non-zero balance is rejected", not commit(A, new_customer(A, "c2", totalCreditPaise=5000, balancePaise=5000)))
    check("customer with invalid phone is rejected", not commit(A, new_customer(A, "c3", phone="12345")))
    check("customer with nameLower mismatch is rejected", not commit(A, new_customer(A, "c4", nameLower="other")))
    check("another shop cannot read my customer", get(B, f"users/{A}/customers/{C}")[0] == 403)
    check("another shop cannot list my customers", call("GET", f"{BASE}/users/{A}/customers", B)[0] == 403)
    check("another shop cannot create a customer in my shop", not commit(B, new_customer(A, "evil")))

    # Ledger: credit and payment
    t1, ok = entry(A, C, "CREDIT", 125050)
    check("credit entry (txn + totals in one batch) is accepted", ok)
    t2, ok = entry(A, C, "PAYMENT", 50000)
    check("payment entry is accepted", ok)
    f = fields(A, f"users/{A}/customers/{C}")
    check("totals are exact after credit+payment", f["totalCreditPaise"] == 125050 and f["totalPaymentPaise"] == 50000
          and f["balancePaise"] == 75050 and f["txnCount"] == 2)

    tid = uuid.uuid4().hex
    check("entry without customer totals update is rejected", not commit(A, txn(A, tid, C, "CREDIT", 1000)))
    check("totals update without an entry is rejected", not commit(A, totals(A, C, "ghost", 1000, 0)))
    tid = uuid.uuid4().hex
    check("totals that disagree with the entry amount are rejected",
          not commit(A, txn(A, tid, C, "CREDIT", 1000), totals(A, C, tid, 2000, 0)))
    tid = uuid.uuid4().hex
    check("credit entry booked as payment in totals is rejected",
          not commit(A, txn(A, tid, C, "CREDIT", 1000), totals(A, C, tid, 0, 1000)))
    for amt, label in ((0, "zero"), (-500, "negative"), (1000000001, "above 1 crore")):
        tid = uuid.uuid4().hex
        check(f"{label} amount is rejected", not commit(A, txn(A, tid, C, "CREDIT", amt), totals(A, C, tid, amt, 0)))
    tid = uuid.uuid4().hex
    check("fractional (double) amount is rejected",
          not commit(A, txn(A, tid, C, "CREDIT", 10.5), totals(A, C, tid, 0, 0)))
    tid = uuid.uuid4().hex
    check("unknown entry type is rejected", not commit(A, txn(A, tid, C, "LOAN", 1000), totals(A, C, tid, 1000, 0)))
    tid = uuid.uuid4().hex
    check("entry dated far in the future is rejected",
          not commit(A, txn(A, tid, C, "CREDIT", 1000, occurredAt=Ts(5 * 86400)), totals(A, C, tid, 1000, 0)))
    check("another shop cannot add entries to my customer",
          not commit(B, txn(A, "x1", C, "CREDIT", 1000), totals(A, C, "x1", 1000, 0)))

    # Immutability
    check("editing an entry's amount is rejected",
          not commit(A, write(f"users/{A}/transactions/{t1}", {"amountPaise": 1}, update=True)))
    check("deleting an entry is rejected", not commit(A, delete(f"users/{A}/transactions/{t1}")))
    check("directly editing a customer balance is rejected",
          not commit(A, write(f"users/{A}/customers/{C}", {"balancePaise": 0, "totalCreditPaise": 50000}, update=True)))
    check("customer name edit is accepted",
          commit(A, write(f"users/{A}/customers/{C}", {"name": "Sita Devi Sharma", "nameLower": "sita devi sharma",
                                                       "updatedAt": SERVER_TIME}, update=True)))

    # Reversal
    r1, ok = reverse(A, C, t2, "PAYMENT", 50000)
    check("reversal of a payment is accepted", ok)
    f = fields(A, f"users/{A}/customers/{C}")
    check("reversal restores the balance exactly", f["totalPaymentPaise"] == 0 and f["balancePaise"] == 125050 and f["txnCount"] == 3)
    check("reversing the same entry twice is rejected", not reverse(A, C, t2, "PAYMENT", 50000)[1])
    check("reversing a reversal is rejected", not reverse(A, C, r1, "PAYMENT", 50000)[1])
    check("reversal with a different amount is rejected", not reverse(A, C, t1, "CREDIT", 100)[1])
    tid = uuid.uuid4().hex
    check("stamping reversedBy without a reversal entry is rejected",
          not commit(A, write(f"users/{A}/transactions/{t1}", {"reversedBy": tid}, update=True)))

    # Archive (soft delete)
    check("archiving a customer is accepted",
          commit(A, write(f"users/{A}/customers/{C}", {"archived": True, "updatedAt": SERVER_TIME}, update=True)))
    check("new entry for an archived customer is rejected", not entry(A, C, "CREDIT", 1000)[1])
    check("un-archiving is rejected",
          not commit(A, write(f"users/{A}/customers/{C}", {"archived": False, "updatedAt": SERVER_TIME}, update=True)))
    check("hard-deleting a customer outside account deletion is rejected", not commit(A, delete(f"users/{A}/customers/{C}")))

    # Concurrency: parallel credits from two devices of the same shop
    C2 = "cust2"
    commit(A, new_customer(A, C2))
    oks = []
    def worker():
        oks.append(entry(A, C2, "CREDIT", 1000)[1])
    threads = [threading.Thread(target=worker) for _ in range(8)]
    [t.start() for t in threads]; [t.join() for t in threads]
    f = fields(A, f"users/{A}/customers/{C2}")
    n = sum(oks)
    check(f"concurrent entries keep totals consistent ({n}/8 committed)",
          n >= 1 and f["totalCreditPaise"] == 1000 * n and f["balancePaise"] == 1000 * n and f["txnCount"] == n)

    # Account deletion
    check("deletion flag cannot be set by another shop",
          not commit(B, write(f"users/{A}", {"deletionRequested": True}, update=True)))
    check("owner sets deletion flag", commit(A, write(f"users/{A}", {"deletionRequested": True}, update=True)))
    check("profile edits are blocked after deletion is requested",
          not commit(A, write(f"users/{A}", {"shopName": "X", "updatedAt": SERVER_TIME}, update=True)))
    check("after deletion request, owner can delete entries", commit(A, delete(f"users/{A}/transactions/{t1}")))
    check("after deletion request, owner can delete customers", commit(A, delete(f"users/{A}/customers/{C}")))
    check("another shop still cannot delete my data", not commit(B, delete(f"users/{A}/customers/{C2}")))
    check("owner can delete profile after deletion request", commit(A, delete(f"users/{A}")))

    failed = [n for n, ok in RESULTS if not ok]
    print(f"\n{len(RESULTS) - len(failed)}/{len(RESULTS)} rules tests passed")
    sys.exit(1 if failed else 0)


if __name__ == "__main__":
    main()
