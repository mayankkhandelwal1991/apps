package com.mayank.appkit

import androidx.core.content.FileProvider

/** Hands the backup file to Google Drive. Its own class so it never clashes with an app's own FileProvider. */
class KitFileProvider : FileProvider()
