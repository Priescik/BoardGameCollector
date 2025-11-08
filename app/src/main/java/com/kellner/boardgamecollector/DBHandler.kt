package com.kellner.boardgamecollector

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import androidx.core.database.getIntOrNull
import androidx.core.database.getStringOrNull
import java.lang.Exception
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class DBHandler(val context: Context, name: String?, factory: SQLiteDatabase.CursorFactory?, version: Int): SQLiteOpenHelper(context, DATABASE_NAME, factory, DATABASE_VERSION){
    companion object{
        private const val DATABASE_NAME = "boardGames.db"
        private const val DATABASE_VERSION = 1
        const val TABLE_BOARDGAMES = "boardGames"
        const val BG_ID = "id"
        const val BG_BGG_ID = "bggId"
        const val BG_TITLE = "title"
        const val BG_ORIGINAL_TITLE = "originalTitle"
        const val BG_YEAR = "year"
        const val BG_DESCRIPTION = "description"
        const val BG_ORDERDATE = "orderDate"
        const val BG_ACQUIREDATE = "acquireDate"
        const val BG_COST = "cost"
        const val BG_SCD = "scd"
        const val BG_EAN_UPC = "eanUpc"
        const val BG_PRODUCTION_CODE = "productionCode"
        const val BG_CURRENT_RANKING = "currentRanking" // historia
        const val BG_TYPE = "type"
        const val BG_COMMENT = "comment"
        const val BG_PIC = "picture"
        const val BG_THUMBNAIL = "thumbnail"
        const val BG_LOCATION = "location"

        const val TABLE_RANKINGS = "rankingHistory"
        const val RANK_ID = "id"
        const val RANK_DATE = "date"
        const val RANK_RANK = "rank"
        const val RANK_BGG_ID = "bggId"

        const val TABLE_DESIGNERS = "designers"
        const val DESIGNERS_NAME = "name"

        const val TABLE_ARTISTS = "artists"
        const val ARTISTS_NAME = "name"

        const val TABLE_GAME_ARTISTS = "gameArtists"
        const val GART_TITLE = "title"
        const val GART_NAME = "name"

        const val TABLE_GAME_DESIGNERS = "gameDesigners"
        const val GDES_TITLE = "title"
        const val GDES_NAME = "name"

        const val TABLE_LOCATIONS = "locations"
        const val LOCATION_NAME = "locName"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createBoardgamesTable = """
            CREATE TABLE $TABLE_BOARDGAMES (
            $BG_ID INTEGER PRIMARY KEY,
            $BG_BGG_ID INTEGER,
            $BG_TITLE TEXT,
            $BG_ORIGINAL_TITLE TEXT,
            $BG_YEAR INTEGER,
            $BG_DESCRIPTION TEXT,
            $BG_ORDERDATE TEXT,
            $BG_ACQUIREDATE TEXT,
            $BG_COST TEXT,
            $BG_SCD TEXT,
            $BG_EAN_UPC TEXT,
            $BG_PRODUCTION_CODE TEXT,
            $BG_CURRENT_RANKING INTEGER,
            $BG_TYPE TEXT,
            $BG_COMMENT TEXT,
            $BG_PIC TEXT,
            $BG_THUMBNAIL TEXT,
            $BG_LOCATION TEXT,
            FOREIGN KEY ($BG_LOCATION) REFERENCES $TABLE_LOCATIONS($LOCATION_NAME))
        """.trimIndent()
        val createRankingTable = """
            CREATE TABLE $TABLE_RANKINGS ($RANK_ID INTEGER PRIMARY KEY, $RANK_RANK INTEGER, $RANK_BGG_ID INTEGER, $RANK_DATE TEXT,
            FOREIGN KEY ($RANK_BGG_ID) REFERENCES $TABLE_BOARDGAMES($BG_BGG_ID))
        """.trimIndent()
        val createArtistsTable = "CREATE TABLE $TABLE_ARTISTS($ARTISTS_NAME TEXT PRIMARY KEY)"
        val createGameArtistsTable = """
            CREATE TABLE $TABLE_GAME_ARTISTS ($GART_TITLE TEXT, $GART_NAME TEXT, 
            PRIMARY KEY ($GART_TITLE, $GART_NAME),
            FOREIGN KEY ($GART_TITLE) REFERENCES $TABLE_BOARDGAMES($BG_TITLE),
            FOREIGN KEY ($GART_NAME) REFERENCES $TABLE_ARTISTS($ARTISTS_NAME))
        """.trimIndent()
        val createDesignersTable = "CREATE TABLE $TABLE_DESIGNERS($DESIGNERS_NAME TEXT PRIMARY KEY)"
        val createGameDesignersTable = """
            CREATE TABLE $TABLE_GAME_DESIGNERS ($GDES_TITLE TEXT, $GDES_NAME TEXT, 
            PRIMARY KEY ($GDES_TITLE, $GDES_NAME),
            FOREIGN KEY ($GDES_TITLE) REFERENCES $TABLE_BOARDGAMES($BG_TITLE),
            FOREIGN KEY ($GDES_NAME) REFERENCES $TABLE_DESIGNERS($DESIGNERS_NAME))
        """.trimIndent()
        val createLocationTable = "CREATE TABLE $TABLE_LOCATIONS($LOCATION_NAME TEXT PRIMARY KEY)"
        db?.execSQL(createLocationTable)
        db?.execSQL(createBoardgamesTable)
        db?.execSQL(createRankingTable)
        db?.execSQL(createArtistsTable)
        db?.execSQL(createGameArtistsTable)
        db?.execSQL(createDesignersTable)
        db?.execSQL(createGameDesignersTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_BOARDGAMES")
        onCreate(db)
    }

    fun addRankingEntry(bggId: Int, rank: Int): Boolean {
        try{
            val values = ContentValues()
            values.put(RANK_BGG_ID, bggId)
            values.put(RANK_DATE, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
            values.put(RANK_RANK, rank)
            val db = this.writableDatabase
            db.insert(TABLE_RANKINGS, null, values)

            val currentRank = ContentValues()
            currentRank.put(BG_CURRENT_RANKING, rank)
            db.update(TABLE_BOARDGAMES, currentRank, "$RANK_BGG_ID = ?", arrayOf(bggId.toString()))

            db.close()
            return true
        }
        catch (e: Exception){
            return false
        }

    }

    fun getRankingHistory(bggId: Int): List<String> {
        val query = "SELECT * FROM $TABLE_RANKINGS WHERE $RANK_BGG_ID = $bggId"
        val db = this.writableDatabase
        val cursor = db.rawQuery(query, null)
        var list: List<String> = emptyList()
        if (cursor.moveToFirst()) {
            do {
                list = list.plus(cursor.getString(cursor.getColumnIndex(RANK_DATE)).toString())
                list = list.plus(cursor.getIntOrNull(cursor.getColumnIndex(RANK_RANK)).toString())
            } while (cursor.moveToNext())
        }
        db.close()
        return list
    }

    fun addGames(gameList: List<BoardGame>) : Int {
        var count = 0
        val db = this.writableDatabase

        for (boardGame in gameList) {
            val values = ContentValues()
            values.put(BG_BGG_ID, boardGame.bggID)
            values.put(BG_TITLE, boardGame.title)
            values.put(BG_ORIGINAL_TITLE, boardGame.originalTitle)
            values.put(BG_YEAR, boardGame.year)
            values.put(BG_DESCRIPTION, boardGame.description)
            values.put(BG_ORDERDATE, boardGame.orderDate)
            values.put(BG_ACQUIREDATE, boardGame.acquireDate)
            values.put(BG_COST, boardGame.cost)
            values.put(BG_SCD, boardGame.scd)
            values.put(BG_EAN_UPC, boardGame.eanUpc)
            values.put(BG_PRODUCTION_CODE, boardGame.productionCode)
            values.put(BG_CURRENT_RANKING, boardGame.currentRanking)
            values.put(BG_TYPE, boardGame.type)
            values.put(BG_COMMENT, boardGame.comment)
            values.put(BG_PIC, boardGame.picture)
            values.put(BG_THUMBNAIL, boardGame.picture)
            values.put(BG_LOCATION, boardGame.location)
            try {
                db.insert(TABLE_BOARDGAMES, null, values)
                count++
            } catch (e: SQLiteConstraintException) {}
        }
        db.close()
        return count
    }

    fun addGame(boardGame: BoardGame) : Boolean{
        if (listGames(null, findS = boardGame.title).isNotEmpty())
            return false

        val values = ContentValues()
        values.put(BG_BGG_ID, boardGame.bggID)
        values.put(BG_TITLE, boardGame.title)
        values.put(BG_ORIGINAL_TITLE, boardGame.originalTitle)
        values.put(BG_YEAR, boardGame.year)
        values.put(BG_DESCRIPTION, boardGame.description)
        values.put(BG_ORDERDATE, boardGame.orderDate)
        values.put(BG_ACQUIREDATE, boardGame.acquireDate)
        values.put(BG_COST, boardGame.cost)
        values.put(BG_SCD, boardGame.scd)
        values.put(BG_EAN_UPC, boardGame.eanUpc)
        values.put(BG_PRODUCTION_CODE, boardGame.productionCode)
        values.put(BG_CURRENT_RANKING, boardGame.currentRanking)
        values.put(BG_TYPE, boardGame.type)
        values.put(BG_COMMENT, boardGame.comment)
        values.put(BG_PIC, boardGame.picture)
        values.put(BG_THUMBNAIL, boardGame.picture)
        values.put(BG_LOCATION, boardGame.location)
        val db = this.writableDatabase
        return try {
            db.insert(TABLE_BOARDGAMES, null, values)
            for (art in boardGame.artists){
                newArtist(art)
                attachArtist(art, boardGame.title)
            }
            for (des in boardGame.designers){
                newDesigner(des)
                attachDesigner(des, boardGame.title)
            }
            addRankingEntry(boardGame.bggID, boardGame.currentRanking ?: 0)
            db.close()
            true
        } catch (e: SQLiteConstraintException) {
            db.close()
            false
        }
    }

    fun deleteGame(gameName: String?) :Boolean {
        val bgId = listGames(null, findS = gameName)[0].id
        val db = this.writableDatabase
        db.delete(TABLE_RANKINGS, "$RANK_ID = ?", arrayOf((bgId.toString())))
        db.delete(TABLE_GAME_DESIGNERS, "$GDES_TITLE = ?", arrayOf((gameName)))
        db.delete(TABLE_GAME_ARTISTS, "$GART_TITLE = ?", arrayOf((gameName)))
        val result = db.delete(TABLE_BOARDGAMES, "$BG_TITLE LIKE ?", arrayOf((gameName)))
        db.close()
        return result != 0
    }

    fun editGame(boardGame: BoardGame) : Boolean {
        val values = ContentValues()
        values.put(BG_BGG_ID, boardGame.bggID)
        values.put(BG_TITLE, boardGame.title)
        values.put(BG_ORIGINAL_TITLE, boardGame.originalTitle)
        values.put(BG_YEAR, boardGame.year)
        values.put(BG_DESCRIPTION, boardGame.description)
        values.put(BG_ORDERDATE, boardGame.orderDate)
        values.put(BG_ACQUIREDATE, boardGame.acquireDate)
        values.put(BG_COST, boardGame.cost)
        values.put(BG_SCD, boardGame.scd)
        values.put(BG_EAN_UPC, boardGame.eanUpc)
        values.put(BG_PRODUCTION_CODE, boardGame.productionCode)
        values.put(BG_CURRENT_RANKING, boardGame.currentRanking)
        values.put(BG_TYPE, boardGame.type)
        values.put(BG_COMMENT, boardGame.comment)
        values.put(BG_PIC, boardGame.picture)
        values.put(BG_THUMBNAIL, boardGame.picture)
        values.put(BG_LOCATION, boardGame.location)


        /*for (n in boardGame.artists) {
                dbHandler.newArtist(n)
                dbHandler.attachArtist(n, boardGame.title)
            }
            for (n in boardGame.designers) {
                dbHandler.newDesigner(n)
                dbHandler.attachDesigner(n, boardGame.title)
            }*/
        val db = this.writableDatabase
        return try{
            db.update(TABLE_BOARDGAMES, values, "$BG_ID = ?", arrayOf(boardGame.id.toString()))

            true
        } catch (e: Exception){
            false
        } finally {
            db.close()
        }
    }

    fun listGames(sort: String?, findI: Int? = null, findS: String? = null): List<BoardGame> {
        val order: String? = when (sort) {
            "yearSort" -> BG_YEAR
            "rankingSort" -> BG_CURRENT_RANKING
            else -> BG_TITLE
        }
        val where = when (findS) {
            null -> when (findI){
                null -> ""
                else -> "WHERE $BG_ID = $findI"
            }
            "%%" -> ""
            "" -> ""
            else -> "WHERE $BG_TITLE LIKE \"$findS\""
        }
        val query = "SELECT * FROM $TABLE_BOARDGAMES $where ORDER BY $order"
//        Log.i("Q", query)
        val db = this.writableDatabase
        val cursor = db.rawQuery(query, null)
        var list: List<BoardGame> = emptyList()
        if (cursor.moveToFirst()) {
            do {
                val bg = BoardGame()
                bg.id = cursor.getInt(cursor.getColumnIndex(BG_ID))
                bg.bggID = cursor.getInt(cursor.getColumnIndex(BG_BGG_ID))
                bg.title = cursor.getString(cursor.getColumnIndex(BG_TITLE))
                bg.year = cursor.getIntOrNull(cursor.getColumnIndex(BG_YEAR))
                bg.originalTitle = cursor.getStringOrNull(cursor.getColumnIndex(BG_ORIGINAL_TITLE))
                bg.description = cursor.getString(cursor.getColumnIndex(BG_DESCRIPTION))
                bg.orderDate = cursor.getStringOrNull(cursor.getColumnIndex(BG_ORDERDATE))
                bg.acquireDate = cursor.getStringOrNull(cursor.getColumnIndex(BG_ACQUIREDATE))
                bg.cost = cursor.getStringOrNull(cursor.getColumnIndex(BG_COST))
                bg.scd = cursor.getStringOrNull(cursor.getColumnIndex(BG_SCD))
                bg.eanUpc = cursor.getStringOrNull(cursor.getColumnIndex(BG_EAN_UPC))
                bg.productionCode = cursor.getStringOrNull(cursor.getColumnIndex(BG_PRODUCTION_CODE))
                bg.currentRanking = cursor.getIntOrNull(cursor.getColumnIndex(BG_CURRENT_RANKING))
                bg.type = cursor.getStringOrNull(cursor.getColumnIndex(BG_TYPE))
                bg.comment = cursor.getStringOrNull(cursor.getColumnIndex(BG_COMMENT))
                bg.picture = cursor.getStringOrNull(cursor.getColumnIndex(BG_PIC))
                bg.thumbnail = cursor.getStringOrNull(cursor.getColumnIndex(BG_THUMBNAIL))
                bg.location = cursor.getStringOrNull(cursor.getColumnIndex(BG_LOCATION))

                bg.artists = getArtists(bg.title)
                bg.designers = getDesigners(bg.title)
                list = list.plus(bg)
            } while (cursor.moveToNext())
        }
        db.close()
        return list
    }

    fun getBggIds(): List<Int> {

        val query = "SELECT $BG_BGG_ID FROM $TABLE_BOARDGAMES"
        val db = this.writableDatabase
        val cursor = db.rawQuery(query, null)
        var list: List<Int> = emptyList()
        if (cursor.moveToFirst()) {
            do {
                list = list.plus(cursor.getInt(cursor.getColumnIndex(BG_BGG_ID)))
            } while (cursor.moveToNext())
        }
        db.close()
        return list
    }

    fun newArtist(name: String): Boolean {
        val values = ContentValues()
        values.put(ARTISTS_NAME, name)
        val db = this.writableDatabase
        try {
            if (db.insert(TABLE_ARTISTS, null, values) > -1) {
                db.close()
                return true
            }
        }
        catch (e: SQLiteConstraintException) {
            db.close()
            return false
        }
        return false
    }

    fun attachArtist(name: String, title: String): Boolean {
        val values = ContentValues()
        values.put(GART_NAME, name)
        values.put(GART_TITLE, title)
        val db = this.writableDatabase
        if (db.insert(TABLE_GAME_ARTISTS, null, values) > -1){
            db.close()
            return true
        }
        db.close()
        return false
    }

    private fun getArtists(title: String): List<String> {
        val query = "SELECT $GART_NAME FROM $TABLE_GAME_ARTISTS WHERE $GART_TITLE = \"$title\""
        val db = this.writableDatabase
        val cursor = db.rawQuery(query, null)
        var list: List<String> = emptyList()
        if (cursor.moveToFirst()) {
            do {
                list = list.plus(cursor.getString(cursor.getColumnIndex(GART_NAME)))
            } while (cursor.moveToNext())
        }
        db.close()
        return list
    }

    fun newDesigner(name: String): Boolean {
        val values = ContentValues()
        values.put(DESIGNERS_NAME, name)
        val db = this.writableDatabase
        try {
            if (db.insert(TABLE_DESIGNERS, null, values) > -1){
                db.close()
                return true
            }
        }
        catch (e: SQLiteConstraintException) {
            db.close()
            return false
        }
        return false
    }

    fun attachDesigner(name: String, title: String): Boolean {
        val values = ContentValues()
        values.put(GDES_NAME, name)
        values.put(GDES_TITLE, title)
        val db = this.writableDatabase
        if (db.insert(TABLE_GAME_DESIGNERS, null, values) > -1){
            db.close()
            return true
        }
        db.close()
        return false
    }

    private fun getDesigners(title: String): List<String> {
        val query = "SELECT $GDES_NAME FROM $TABLE_GAME_DESIGNERS WHERE $GDES_TITLE = \"$title\""
        val db = this.writableDatabase
        val cursor = db.rawQuery(query, null)
        var list: List<String> = emptyList()
        if (cursor.moveToFirst()) {
            do {
                list = list.plus(cursor.getString(cursor.getColumnIndex(GDES_NAME)))
            } while (cursor.moveToNext())
        }
        db.close()
        return list
    }

    fun getLocations(): List<String> {
        val query = "SELECT $LOCATION_NAME FROM $TABLE_LOCATIONS"
        val db = this.writableDatabase
        val cursor = db.rawQuery(query, null)
        var list: List<String> = emptyList()
        if (cursor.moveToFirst()) {
            do {
                list = list.plus(cursor.getString(cursor.getColumnIndex(LOCATION_NAME)))
            } while (cursor.moveToNext())
        }
        db.close()
        return list
    }

    fun addLocation(name: String): Boolean {
        val values = ContentValues()
        values.put(LOCATION_NAME, name)
        val db = this.writableDatabase
        try {
            if (db.insert(TABLE_LOCATIONS, null, values) > -1){
                db.close()
                return true
            }
        }
        catch (e: SQLiteConstraintException) {
            db.close()
            return false
        }
        return false
    }

    fun changeLocation(title: String, location: String) : Boolean {
        val values = ContentValues()
        values.put(BG_LOCATION, location)

        val db = this.writableDatabase
        return try{
            db.update(TABLE_BOARDGAMES, values, "$BG_TITLE = ?", arrayOf(title))
            true
        } catch (e: Exception){
            false
        } finally {
            db.close()
        }
    }


    fun deleteLocation(loc: String?) :Boolean {
        val db = this.writableDatabase
        val result = db.delete(TABLE_LOCATIONS, "$LOCATION_NAME = ?", arrayOf((loc)))
        db.close()
        return result != 0
    }

    fun isLocationEmpty(loc: String) : Boolean {
        val query = "SELECT $BG_ID FROM $TABLE_BOARDGAMES WHERE $BG_LOCATION = \"$loc\""
        val db = this.writableDatabase
        val cursor = db.rawQuery(query, null)
        if (cursor.moveToFirst()) {
            db.close()
            return false
        }
        db.close()
        return true
    }
}