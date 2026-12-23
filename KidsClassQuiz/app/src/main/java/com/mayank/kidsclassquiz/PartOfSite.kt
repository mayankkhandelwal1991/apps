package com.mayank.kidsclassquiz

/**
 * This app shows one part of the Kids Quiz website (https://mayankkhandelwal1991.github.io/kidsQuiz/).
 * [allowed] says which pages belong to it; links to the other pages keep the child in the app, and
 * [SCRIPT] hides the buttons that lead to them.
 */
object PartOfSite {
    const val SITE = "https://mayankkhandelwal1991.github.io/kidsQuiz/"

    /** quiz2.html signs in as a guest and opens the quiz home. */
    const val HOME = "quiz2.html"

    fun isHome(p: String) = false

    /** Everything except the games (games/, friends' games in multiplayer/, the games front page). */
    fun allowed(p: String): Boolean =
        !(p.startsWith("games/") || p.startsWith("multiplayer/") || p == "" || p == "index.html")

    /** Home tiles and sheets that open games (Games, Friends, the festival games, "Play with a friend"), and the sign-out button (guests only here). */
    private const val CSS = ".hm-tile.t-games,.hm-tile.t-multi,#hmFestT,.kqd-fr .pl,#hmGameGroups,#gameModeModal,#pfAuthBtn{display:none!important}"

    /** Page path inside the site ("games/index.html"), without ?query and #hash. */
    fun page(url: String): String =
        if (url.startsWith(SITE)) url.removePrefix(SITE).substringBefore('#').substringBefore('?') else "-"

    val SCRIPT = "(function(){function a(){if(document.getElementById('kqPart'))return;var s=document.createElement('style');" +
        "s.id='kqPart';s.textContent='" + CSS + "';(document.head||document.documentElement).appendChild(s);}" +
        "try{a();document.addEventListener('DOMContentLoaded',a);}catch(e){}})();"
}
