package com.kellner.boardgamecollector

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.io.InputStream
import java.net.URL
import android.util.DisplayMetrics

class BGGSearchActivity : AppCompatActivity() {

    private lateinit var nameInput: EditText
    private lateinit var gameList: List<BoardGame>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bgg_search)

        nameInput = findViewById(R.id.titleEditText)
//        val displayMetrics = DisplayMetrics()
//        windowManager.defaultDisplay.getMetrics(displayMetrics)
//        nameInput.maxWidth = displayMetrics.widthPixels

        val urlReader = UrlReader("", this, "games.txt")
        gameList = urlReader.readXml()
        displayGames(gameList)
    }

    inner class UrlReader(link: String, context: Context, fileName: String) : UrlHandler(link, context, fileName) {

        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            gameList = readXml()
            displayGames(gameList)
        }
    }

    fun searchButton(v: View) {
        val link = "https://www.boardgamegeek.com/xmlapi2/search?query=" + nameInput.text + "&type=boardgame"
        val urlReader = UrlReader(link, this, "games.txt")
        urlReader.execute()
    }


    fun displayGames(gameList: List<BoardGame>){
        val table: TableLayout = findViewById(R.id.displayTable)
        table.removeAllViews()
        for (game in gameList) {
            val row = TableRow(this)
            val rank = TextView(this)
            row.addView(rank)

            val linearLayout = LinearLayout(this)
            linearLayout.orientation = LinearLayout.VERTICAL;

            val title = TextView(this)
            title.text = game.title
            linearLayout.addView(title)

            val year = TextView(this)
            year.text = (game.year ?: "").toString()
            linearLayout.addView(year)

            val description = TextView(this)
            description.text = game.description
            linearLayout.addView(description)

            row.addView(linearLayout)

            row.setOnClickListener{ goToDetails(game.bggID, game.title) }

            table.addView(row)
        }
    }

    fun goToEmpty(v: View){
        val i = Intent(this, DetailsActivity::class.java)
        i.putExtra("mode", "blank")
        startActivityForResult(i, 9997)
    }

    private fun goToDetails(bggId: Int, title: String) {
        val i = Intent(this, DetailsActivity::class.java)
        i.putExtra("mode", "URL")
        i.putExtra("bggId", bggId)
        i.putExtra("title", title)
        startActivityForResult(i, 9998)
    }
}