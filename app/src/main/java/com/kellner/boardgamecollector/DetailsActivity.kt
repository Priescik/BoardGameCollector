package com.kellner.boardgamecollector

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.InputType
import android.text.method.Touch
import android.util.Log
import android.view.View
import android.widget.*
import com.squareup.picasso.Picasso

class DetailsActivity : AppCompatActivity() {

    lateinit var title: String
    lateinit var mode: String

    lateinit var pictureView: ImageView
    lateinit var titleView: TextView
    lateinit var originalTitleView: EditText
    lateinit var typeView: EditText
    lateinit var yearView: EditText
    lateinit var descriptionView: EditText
    lateinit var designersView: EditText
    lateinit var artistsView: EditText
    lateinit var rankingView: EditText
    lateinit var costView: EditText
    lateinit var orderView: EditText
    lateinit var acquireView: EditText
    lateinit var commentView: EditText
    lateinit var scdView: EditText
    lateinit var eanView: EditText
    lateinit var codeView: EditText

    lateinit var addButton:Button
    lateinit var removeButton:Button
    lateinit var editButton:Button
    lateinit var rankingButton:Button
    private var boardGame = BoardGame()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_details)

        pictureView = findViewById(R.id.imageView)
        titleView = findViewById(R.id.titleEditText)
        originalTitleView = findViewById(R.id.originalTitleEditText)
        typeView = findViewById(R.id.typeEditText)
        yearView = findViewById(R.id.yearEditText)
        descriptionView = findViewById(R.id.descriptionEditText)
        descriptionView.isSingleLine = false
        designersView = findViewById(R.id.designersEditText)
        designersView.isSingleLine = false
        artistsView = findViewById(R.id.artistsEditText)
        artistsView.isSingleLine = false
        rankingView = findViewById(R.id.currentRankingEditText)
        costView = findViewById(R.id.costEditText)
        orderView = findViewById(R.id.orderEditText)
        acquireView = findViewById(R.id.acquireEditText)
        commentView = findViewById(R.id.commentEditText)
        artistsView.isSingleLine = false
        scdView = findViewById(R.id.scdEditText)
        eanView = findViewById(R.id.eanUpcEditText)
        codeView = findViewById(R.id.costEditText)

        addButton = findViewById(R.id.addButton)
        removeButton = findViewById(R.id.removeButton)
        editButton = findViewById(R.id.editButton)
        rankingButton = findViewById(R.id.rankingButton)

        val extras = intent.extras ?: return
        mode = extras.getString("mode") ?: return

        when (mode) {
            "DB" -> {
                editButton.setOnClickListener { editModeButton(mode) }
                val id = extras.getInt("id")
                Log.i("id", id.toString())
                val dbHandler = DBHandler(this, null, null, 1)
                val games = dbHandler.listGames(null, findI = id)
                Log.i("bglen", games.size.toString())
                if (games.isNotEmpty()) {
                    boardGame = games[0]
                    Log.i("bg", boardGame.title)
                    displayDetails(boardGame)
                }
                else {return} //error
                removeButton.isEnabled = true
                addButton.isEnabled = false
                if (boardGame.type != getString(R.string.expansion))
                    rankingButton.visibility = View.VISIBLE
                setEditable(0)
            }
            "URL" -> {
                editButton.setOnClickListener { editModeButton(mode) }
                val bggId = extras.getInt("bggId")
                title = extras.getString("title").toString()
                val link = "https://www.boardgamegeek.com/xmlapi2/thing?id=$bggId&stats=1"
                val urlHandler = DetailReader(link, this, "details.xml")
                urlHandler.execute()
                setEditable(0)
                removeButton.isEnabled = false
                addButton.isEnabled = true
            }
            "blank" -> {
                editButton.setOnClickListener { editModeButton(mode) }
                setEditable(1)
                removeButton.isEnabled = false
                addButton.isEnabled = true
            }
        }
    }

    inner class DetailReader(link: String, context: Context, fileName: String) : UrlHandler(link, context, fileName) {
        override fun onPostExecute(result: String?) {
            super.onPostExecute(result)
            val games = readXml()
            if (games.isNotEmpty()){ //should never be anyway
                games[0].title = title
                boardGame = games[0]
                displayDetails(boardGame)
            }
        }
    }

    private fun displayDetails(game: BoardGame) {
//        Picasso.get().load("https://commons.wikimedia.org/wiki/File:No_image_available.svg").into(pictureView)
        Picasso.get().load(game.picture).into(pictureView)
        titleView.text = game.title
        originalTitleView.setText(game.originalTitle)
        typeView.setText(game.type)
        yearView.setText(game.year.toString())
        descriptionView.setText(game.description)
        designersView.setText(game.designers.joinToString())
        artistsView.setText(game.artists.joinToString())
        rankingView.setText(game.currentRanking.toString())
        costView.setText(game.currentRanking.toString())
        orderView.setText(game.orderDate)
        acquireView.setText(game.acquireDate)
        scdView.setText(game.scd)
        eanView.setText(game.eanUpc)
        codeView.setText(game.productionCode)
    }

    fun addGameButton(v: View) {
        val dbHandler = DBHandler(this, null, null, 1)
        if (dbHandler.addGame(boardGame)) {
            Toast.makeText(this, getString(R.string.added), Toast.LENGTH_SHORT).show()
            removeButton.isEnabled = true
            addButton.isEnabled = false
//            dbHandler.addRankingEntry(boardGame.bggID, boardGame.currentRanking ?: 0)
//            for (n in boardGame.artists) {
//                dbHandler.newArtist(n)
//                dbHandler.attachArtist(n, boardGame.title)
//            }
//            for (n in boardGame.designers) {
//                dbHandler.newDesigner(n)
//                dbHandler.attachDesigner(n, boardGame.title)
//            }
        }
        else{
            Toast.makeText(this, R.string.duplicate_title, Toast.LENGTH_SHORT).show()
            addButton.isEnabled = false
            removeButton.isEnabled = true
        }
    }

    fun removeGameButton(v: View) {
        val dbHandler = DBHandler(this, null, null, 1)
        if (dbHandler.deleteGame(boardGame.title)) {
            Toast.makeText(this, getString(R.string.removed), Toast.LENGTH_SHORT).show()
            removeButton.isEnabled = false
            addButton.isEnabled = true
            mode = "BBG"
        }
        else
            Toast.makeText(this, R.string.not_in_db, Toast.LENGTH_SHORT).show()
    }

    fun goToRankingHistory(v: View) {
        val i = Intent(this, RankingHistory::class.java)
//        i.putExtra("title", title)
        i.putExtra("bggId", boardGame.bggID)
        startActivityForResult(i, 9996)
    }

    private fun editModeButton(mode: String) {
        //mode DB -> editing in database
        //mode URL -> editing from BBG or blank
        if (mode == "DB"){
            editButton.text = getString(R.string.Save)
            addButton.isEnabled = false
            removeButton.isEnabled = false
        }
        else{
            editButton.text = getString(R.string.Done)
            addButton.isEnabled = false
            removeButton.isEnabled = false
        }
        setEditable(2)
        editButton.setOnClickListener { editDoneButton(mode) }
    }

    private fun editDoneButton(mode: String){
        editButton.requestFocus() //nie działa tak jakbym chciał ;/
        editButton.text = getString(R.string.Edit)
        setEditable(0)
//        boardGame.title = titleView.text.toString()
//        boardGame.year =  yearView.text.toString().toIntOrNull()
//        boardGame.originalTitle =  originalTitleView.text.toString()
        boardGame.description =  descriptionView.text.toString()
//        boardGame.designers = designersView.text.toString().split(", ")
//        boardGame.artists = artistsView.text.toString().split(", ")
        boardGame.orderDate =  orderView.text.toString()
        boardGame.acquireDate = acquireView.text.toString()
        boardGame.cost =  costView.text.toString()
        boardGame.scd =  scdView.text.toString()
        boardGame.eanUpc =  eanView.text.toString()
        boardGame.productionCode =  codeView.text.toString()
        boardGame.currentRanking =  rankingView.text.toString().toIntOrNull()
        boardGame.type =  typeView.text.toString()
        boardGame.comment =  commentView.text.toString()

        if (mode == "DB"){ //game is in DB
            removeButton.isEnabled = true
            val dbHandler = DBHandler(this, null, null, 1)
            if (dbHandler.editGame(boardGame))
                Toast.makeText(this, R.string.game_updated, Toast.LENGTH_SHORT).show()
            else
                Toast.makeText(this, R.string.error_occur, Toast.LENGTH_SHORT).show()
        }
        else{ //game viewed from BGG
            addButton.isEnabled = true
        }

        editButton.setOnClickListener { editModeButton(mode) }

    }

    private fun setEditable(mode: Int) {
        val tab: TableLayout = findViewById(R.id.tableLayout)
        when (mode) {
            0 -> for (v in 0 until tab.childCount) {((tab.getChildAt(v) as TableRow).getChildAt(1) as EditText).inputType = InputType.TYPE_NULL}
            1 -> for (v in 0 until tab.childCount) {((tab.getChildAt(v) as TableRow).getChildAt(1) as EditText).inputType = InputType.TYPE_CLASS_TEXT}
            2 -> {
                titleView.inputType = InputType.TYPE_NULL
                originalTitleView.inputType = InputType.TYPE_NULL
                typeView.inputType = InputType.TYPE_NULL
                yearView.inputType = InputType.TYPE_NULL
                descriptionView.inputType = InputType.TYPE_CLASS_TEXT
                designersView.inputType = InputType.TYPE_NULL
                artistsView.inputType = InputType.TYPE_NULL
                rankingView.inputType = InputType.TYPE_NULL
                costView.inputType = InputType.TYPE_CLASS_TEXT
                orderView.inputType = InputType.TYPE_CLASS_TEXT
                acquireView.inputType = InputType.TYPE_CLASS_TEXT
                commentView.inputType = InputType.TYPE_CLASS_TEXT
                scdView.inputType = InputType.TYPE_CLASS_TEXT
                eanView.inputType = InputType.TYPE_CLASS_TEXT
                codeView.inputType = InputType.TYPE_CLASS_TEXT
            }
        }
        descriptionView.isSingleLine = false
        designersView.isSingleLine = false
        artistsView.isSingleLine = false
    }
}