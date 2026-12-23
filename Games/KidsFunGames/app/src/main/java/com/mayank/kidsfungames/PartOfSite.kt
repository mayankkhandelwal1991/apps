package com.mayank.kidsfungames

/**
 * This app shows one part of the Kids Quiz website (https://mayankkhandelwal1991.github.io/kidsQuiz/).
 * [allowed] says which pages belong to it; links to the other pages keep the child in the app, and
 * [SCRIPT] hides the buttons that lead to them.
 */
object PartOfSite {
    const val SITE = "https://mayankkhandelwal1991.github.io/kidsQuiz/"

    /** The games hub is the start page. */
    const val HOME = "games/index.html"

    fun isHome(p: String) = p == HOME || p == "games/" || p == "games"

    /** Games, friends' games (multiplayer), challenges from a friend, leaderboards, privacy policy. */
    fun allowed(p: String): Boolean =
        p.startsWith("games/") || p.startsWith("multiplayer/") || p.startsWith("c/") ||
            p == "leaderboard.html" || p == "privacy_policy.html"

    /** The games hub's 🏠 button leads to the Kids Quiz home: hidden here. */
    private const val CSS = "#hHome{display:none!important}"

    /** Page path inside the site ("games/index.html"), without ?query and #hash. */
    fun page(url: String): String =
        if (url.startsWith(SITE)) url.removePrefix(SITE).substringBefore('#').substringBefore('?') else "-"

    val SCRIPT = "(function(){function a(){if(document.getElementById('kqPart'))return;var s=document.createElement('style');" +
        "s.id='kqPart';s.textContent='" + CSS + "';(document.head||document.documentElement).appendChild(s);}" +
        "try{a();document.addEventListener('DOMContentLoaded',a);}catch(e){}})();"
}
