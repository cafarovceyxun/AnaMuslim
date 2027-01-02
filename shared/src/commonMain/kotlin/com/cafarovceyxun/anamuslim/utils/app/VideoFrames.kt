package com.cafarovceyxun.anamuslim.utils.app

/**
 * Videonun bərabər aralıqlı [count] kadrı, JPEG baytları (alınmayan kadr düşür). [url] həm uzaq, həm yerli ünvan ola
 * bilər; uzaq videodan yalnız lazım olan hissə oxunur, fayl bütöv endirilmir.
 */
internal expect suspend fun videoFrames(url: String, count: Int, maxHeightPx: Int): List<ByteArray>
