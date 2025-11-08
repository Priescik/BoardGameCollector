package com.kellner.boardgamecollector

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class RankingHistory : AppCompatActivity() {

    private lateinit var table: TableLayout
//    lateinit var title: String
    var bggId: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ranking_history)

        val extras = intent.extras ?: return

        bggId = extras.getInt("bggId") ?: return
//        title = extras.getString("title") ?: return
        table = findViewById(R.id.table)
        displayHistory()
    }

    inner class RankReader(link: String, val context2: Context, fileName: String) : UrlHandler(link, context2, fileName) {
        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val games = readXml()
            if (games.isNotEmpty() && games[0].currentRanking != null){
                val newRank = games[0].currentRanking ?: 0
                val dbHandler = DBHandler(context2, null, null, 1)
                if (dbHandler.addRankingEntry(bggId, newRank))
                    addRow(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), newRank.toString())
            }
        }
    }

    private fun displayHistory(){
        val dbHandler = DBHandler(this,null,null,1)
        val list = dbHandler.getRankingHistory(bggId)

        for (i in list.indices step 2){
            addRow(list[i], list[i+1])
        }
    }
    private fun addRow(d: String, r: String){
        val row = TableRow(this)
//        row.gravity = View.TEXT_ALIGNMENT_GRAVITY
        row.gravity = Gravity.CENTER_HORIZONTAL

        val date = TextView(this)
//        date.textAlignment = View.TEXT_ALIGNMENT_CENTER
        date.gravity = Gravity.CENTER_HORIZONTAL
        date.text = d
        row.addView(date)

        val rank = TextView(this)
//        rank.textAlignment = View.TEXT_ALIGNMENT_CENTER
        rank.gravity = Gravity.CENTER_HORIZONTAL
        rank.text = r
        row.addView(rank)

        table.addView(row)
    }

    fun updateRanking(v: View) {
        val link = "https://www.boardgamegeek.com/xmlapi2/thing?id=$bggId&stats=1"
        val urlHandler = RankReader(link, this, "details.xml")
        urlHandler.execute()
    }
}