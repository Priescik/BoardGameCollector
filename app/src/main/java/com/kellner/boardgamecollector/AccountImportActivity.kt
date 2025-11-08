package com.kellner.boardgamecollector

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class AccountImportActivity : AppCompatActivity() {

    lateinit var input: EditText
    lateinit var progressBar: ProgressBar
    var games: List<BoardGame> = emptyList()
    var detailsLeft = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_account_import)

        input = findViewById(R.id.nicknameInput)
        progressBar = findViewById(R.id.progressBar)
    }

    inner class DetailReader2(link: String, context: Context, val fileName: String) : UrlHandler(link, context, fileName) {
        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            games = games.plus(readXml())
            detailsLeft--
            progressBar.progress++
            File("$filesDir/XML/$fileName").delete()
            if (detailsLeft <= 0) {
                val db = DBHandler(context, null, null, 1)
                val result = db.addGames(games)
                Toast.makeText(context, "Zaimportowano $result gier", Toast.LENGTH_SHORT).show()

                //jak zrobić by "zaimportowano" i "gier" było w jednym resource
                //po angielsku było by "$ games imported"
            }
        }
    }

    inner class CollectionImportReader(link: String, context: Context, fileName: String) : UrlHandler(link, context, fileName) {
        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val ids = readImportXml()
            detailsLeft = ids.size
            progressBar.progress = 0
            progressBar.max = ids.size
            progressBar.visibility = View.VISIBLE
            for (i in ids) {
                val link2 = "https://www.boardgamegeek.com/xmlapi2/thing?id=${i.id}&stats=1"
                val dr = DetailReader2(link2, context, "detail${i.id}.xml")
                dr.execute()
            }
        }
    }

    inner class RankReader2(link: String, context: Context, fileName: String) : UrlHandler(link, context, fileName) {
        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val games = readXml()
            if (games.isNotEmpty()){
                val newRank = games[0].currentRanking ?: 0
                val dbHandler = DBHandler(context, null, null, 1)
                dbHandler.addRankingEntry(games[0].bggID, newRank)
            }
        }
    }

    inner class RankImportReader(link: String, context: Context, fileName: String) : UrlHandler(link, context, fileName) {
        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val importIdsWithRanks = readImportXml()
            val dbHandler = DBHandler(context, null, null, 1)
            var dbIds = dbHandler.getBggIds()
            for (ir in importIdsWithRanks) {
                dbIds = dbIds.minus(ir.id)
                val dbHandler = DBHandler(context, null, null, 1)
                dbHandler.addRankingEntry(ir.id, ir.rank)
            }
            //get details of games that are in DB but not in user import
            for (id in dbIds) {
                val rankReader2 = RankReader2("https://www.boardgamegeek.com/xmlapi2/thing?id=$id&stats=1", context, id.toString()+".xml")
                rankReader2.execute()
            }
        }
    }

    fun importCollection(v: View) {
        if (input.text.isNullOrBlank())
            Toast.makeText(this, "Podaj nazwę użytkownika", Toast.LENGTH_SHORT).show()
        else {
            val link = "https://www.boardgamegeek.com/xmlapi2/collection?username=${input.text}&stats=1"
            val importHandler = CollectionImportReader(link, this, "user.xml")
            importHandler.execute()
        }
    }

    fun updateRanks(v: View) {
        if (input.text.isNullOrBlank())
            Toast.makeText(this, "Podaj nazwę użytkownika", Toast.LENGTH_SHORT).show()
        else {
            val link = "https://www.boardgamegeek.com/xmlapi2/collection?username=${input.text}&stats=1"
            val importHandler = RankImportReader(link, this, "user.xml")
            importHandler.execute()
            Toast.makeText(this, "Uaktualnianie...", Toast.LENGTH_SHORT).show()
        }
    }

}