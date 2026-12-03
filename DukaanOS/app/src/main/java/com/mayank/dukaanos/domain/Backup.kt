package com.mayank.dukaanos.domain

import com.mayank.dukaanos.data.ShopRepository

/**
 * Backup file:
 *     # DukaanOS backup,1
 *     product,id,name,unit,price,cost,track_stock,stock,low_alert,active
 *     bill,id,number,date,created_at,customer,phone,discount,mode,note
 *     item,bill_id,product_id,name,unit,qty,price,cost
 *     move,product_id,kind,date,qty,cost,note
 *     expense,kind,date,amount,note
 */
object ShopCsv {
    const val MAGIC = "# DukaanOS backup"
    const val VERSION = 1

    fun write(s: ShopRepository.Snapshot): String = buildString {
        append("$MAGIC,$VERSION\n")
        append("record,id,name,unit,price,cost,track_stock,stock,low_alert,active\n")
        s.products.forEach { append(CsvKit.row("product", it.id.toString(), it.name, it.unit.code, Money.toEditable(it.pricePaise), Money.toEditable(it.costPaise),
            CsvKit.yn(it.trackStock), it.stockMilli.toString(), it.lowMilli.toString(), CsvKit.yn(it.active))) }
        append("record,id,number,date,created_at,customer,phone,discount,mode,note\n")
        s.bills.forEach { append(CsvKit.row("bill", it.id.toString(), it.number.toString(), it.date.toString(), it.createdAt.toString(), it.customer, it.phone,
            Money.toEditable(it.discountPaise), it.mode.code, it.note)) }
        append("record,bill_id,product_id,name,unit,qty_thousandths,price,cost\n")
        s.items.forEach { append(CsvKit.row("item", it.billId.toString(), it.productId?.toString().orEmpty(), it.name, it.unit.code, it.qtyMilli.toString(),
            Money.toEditable(it.pricePaise), Money.toEditable(it.costPaise))) }
        append("record,product_id,kind,date,qty_thousandths,cost,note\n")
        s.moves.forEach { append(CsvKit.row("move", it.productId.toString(), it.kind.code, it.date.toString(), it.qtyMilli.toString(), Money.toEditable(it.costPaise), it.note)) }
        append("record,kind,date,amount,note\n")
        s.expenses.forEach { append(CsvKit.row("expense", it.kind.code, it.date.toString(), Money.toEditable(it.amountPaise), it.note)) }
    }

    private fun money0(s: String): Long? = if (s.trim().let { it == "0" || it.isEmpty() }) 0L else Money.parseToPaise(s)
    private fun yes(s: String) = s.trim().equals("yes", true)

    data class Parsed(val snapshot: ShopRepository.Snapshot, val skipped: Int)

    fun parse(text: String): Parsed {
        val p = LinkedHashMap<Long, Product>(); val b = LinkedHashMap<Long, Bill>()
        val items = ArrayList<BillItem>(); val moves = ArrayList<StockMove>(); val ex = ArrayList<Expense>()
        var skipped = 0
        for (row in CsvKit.open(text, MAGIC, VERSION)) {
            val ok = when (row[0].trim()) {
                "record" -> true
                "product" -> row.takeIf { it.size >= 10 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val name = CsvKit.clean(it[2], Validation.NAME_MAX).ifEmpty { return@let null }
                    val unit = QtyUnit.fromCode(it[3].trim()) ?: return@let null
                    val price = money0(it[4]) ?: return@let null
                    val cost = money0(it[5]) ?: return@let null
                    val stock = it[7].trim().toLongOrNull() ?: return@let null
                    val low = it[8].trim().toLongOrNull()?.coerceAtLeast(0) ?: return@let null
                    if (id in p) null else Product(id, name, unit, price, cost, yes(it[6]), stock, low, yes(it[9])).also { v -> p[id] = v }
                } != null
                "bill" -> row.takeIf { it.size >= 10 }?.let {
                    val id = it[1].toLongOrNull() ?: return@let null
                    val number = it[2].trim().toIntOrNull() ?: return@let null
                    val date = CsvKit.date(it[3]) ?: return@let null
                    val created = it[4].trim().toLongOrNull() ?: return@let null
                    val discount = money0(it[7]) ?: return@let null
                    val mode = PayMode.fromCode(it[8].trim()) ?: return@let null
                    if (id in b) null else Bill(id, number, date, created, CsvKit.clean(it[5], Validation.NAME_MAX), Validation.cleanPhone(it[6]), discount, mode,
                        CsvKit.clean(it[9], Validation.NOTE_MAX)).also { v -> b[id] = v }
                } != null
                "item" -> row.takeIf { it.size >= 8 }?.let {
                    val bid = it[1].toLongOrNull() ?: return@let null
                    val pid = it[2].trim().takeIf(String::isNotEmpty)?.let { v -> v.toLongOrNull() ?: return@let null }
                    val name = CsvKit.clean(it[3], Validation.NAME_MAX).ifEmpty { return@let null }
                    val unit = QtyUnit.fromCode(it[4].trim()) ?: return@let null
                    val qty = it[5].trim().toLongOrNull()?.takeIf { q -> q > 0 } ?: return@let null
                    val price = money0(it[6]) ?: return@let null
                    val cost = money0(it[7]) ?: return@let null
                    BillItem(0, bid, pid, name, unit, qty, price, cost).also { v -> items += v }
                } != null
                "move" -> row.takeIf { it.size >= 7 }?.let {
                    val pid = it[1].toLongOrNull() ?: return@let null
                    val kind = MoveKind.fromCode(it[2].trim()) ?: return@let null
                    val date = CsvKit.date(it[3]) ?: return@let null
                    val qty = it[4].trim().toLongOrNull() ?: return@let null
                    val cost = money0(it[5]) ?: return@let null
                    StockMove(0, pid, kind, date, qty, cost, CsvKit.clean(it[6], Validation.NOTE_MAX)).also { v -> moves += v }
                } != null
                "expense" -> row.takeIf { it.size >= 5 }?.let {
                    val kind = ExpenseKind.fromCode(it[1].trim()) ?: return@let null
                    val date = CsvKit.date(it[2]) ?: return@let null
                    val amount = Money.parseToPaise(it[3]) ?: return@let null
                    Expense(0, kind, date, amount, CsvKit.clean(it[4], Validation.NOTE_MAX)).also { v -> ex += v }
                } != null
                else -> false
            }
            if (!ok) skipped++
        }
        val iOk = items.filter { it.billId in b.keys }.map { if (it.productId != null && it.productId !in p.keys) it.copy(productId = null) else it }
        val mOk = moves.filter { it.productId in p.keys }
        return Parsed(ShopRepository.Snapshot(p.values.toList(), b.values.toList(), iOk, mOk, ex), skipped + (items.size - iOk.size) + (moves.size - mOk.size))
    }
}
