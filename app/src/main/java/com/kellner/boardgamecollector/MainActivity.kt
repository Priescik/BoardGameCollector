package com.kellner.boardgamecollector

import android.content.Intent
import android.graphics.BitmapFactory
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.core.view.marginLeft
import androidx.core.view.marginRight
import java.io.InputStream
import java.net.URL
import com.squareup.picasso.Picasso

class MainActivity : AppCompatActivity() {

    val REQUEST_CODE = 9999

    lateinit var gameId: TextView
    lateinit var gameName: EditText
    lateinit var gameYear: EditText
    lateinit var gameOriginalTitle: EditText
    lateinit var list: List<BoardGame>
    lateinit var table: TableLayout
    lateinit var filter: EditText
    lateinit var radioGroup: RadioGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

//        this.deleteDatabase("boardGames.db")

        filter = findViewById(R.id.filterEditText)
        radioGroup = findViewById(R.id.radioGroup)
        table = findViewById(R.id.table)
        displayGames()
    }

    override fun onResume() {
        super.onResume()
        displayGames()
    }

    fun refreshButton(v:View){
        displayGames()
    }

    private fun displayGames(){
        val dbHandler = DBHandler(this,null,null,1)
        val sort = resources.getResourceEntryName(radioGroup.checkedRadioButtonId)
        list = dbHandler.listGames(sort, findS = '%' + filter.text.toString() + '%')
        table.removeAllViews()
        for (game in list) {
            val row = TableRow(this)
            row.gravity = Gravity.CENTER_VERTICAL

            val rank = TextView(this)
            rank.setPadding(20, 0, 0, 0)
            rank.text = (game.currentRanking ?: "").toString()
            row.addView(rank)

            val pic = ImageView(this)
            pic.setPadding(20, 0, 0, 0)
            pic.adjustViewBounds = true
            pic.maxHeight = 150
            pic.maxWidth = 150
            Picasso.get().load(game.thumbnail).into(pic)
            row.addView(pic)


            val linearLayout = LinearLayout(this)
            linearLayout.setPadding(20, 0, 0, 0)
            linearLayout.orientation = LinearLayout.VERTICAL;
            val title = TextView(this)
            title.text = game.title
            linearLayout.addView(title)
            val year = TextView(this)
            year.text = (game.year ?: "").toString()
            linearLayout.addView(year)

//            val description = TextView(this)
//            description.text = game.description.subSequence(0, game.description.indexOf('.'))
//            linearLayout.addView(description)

            row.addView(linearLayout)

            row.setOnClickListener{ goToDetails(game.id) }

            table.addView(row)
        }
    }

    fun goToGameSearchActivity(v: View) {
        val i= Intent(this, BGGSearchActivity::class.java)
        startActivityForResult(i, REQUEST_CODE)
    }

    fun goToImportActivity(v: View) {
        val i= Intent(this, AccountImportActivity::class.java)
        startActivityForResult(i, REQUEST_CODE)
    }


    fun goToLocationsActivity(v: View) {
        val i= Intent(this, LocationsActivity::class.java)
        startActivityForResult(i, REQUEST_CODE)
    }

    private fun goToDetails(id: Int) {
        val i = Intent(this, DetailsActivity::class.java)
        i.putExtra("mode", "DB")
        Log.i("main-id",id.toString())
        i.putExtra("id", id)
        startActivityForResult(i, REQUEST_CODE)
    }
}