package com.kellner.boardgamecollector

import java.util.*

class BoardGame {
    var id: Int = -1
    var bggID: Int = 0
    var title: String = "Empty title"
    var originalTitle: String? = null
    var year: Int? = null
    var description: String = ""
    var orderDate: String? = null
    var acquireDate: String? = null
    var cost: String? = null
    var scd: String? = null
    var eanUpc: String? = null
    var productionCode: String? = null
    var currentRanking: Int? = null
    var type: String? = null
    var comment: String? = null
    var thumbnail: String? = null
    var picture: String? = null
    var artists: List<String> = emptyList()
    var designers: List<String> = emptyList()
    var parentGame: String? = null
    var location: String? = null

    constructor(id:Int, title: String){
        this.id = id
        this.title = title
    }

    constructor(title: String){
        this.title = title
    }

    constructor()
}

//// projektanci
//// artyści"