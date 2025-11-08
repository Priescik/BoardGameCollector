 package com.kellner.boardgamecollector

import android.content.DialogInterface
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.squareup.picasso.Picasso

class LocationsActivity : AppCompatActivity() {

    private lateinit var listLayout: LinearLayout
    private lateinit var searchInput: EditText
    private var listGroups: List<String> = emptyList()
    private var listGroupContents: List<TableLayout> = emptyList()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_locations)

        listLayout = findViewById(R.id.linearLayout)
        searchInput = findViewById(R.id.filterEditText)

        val dbHandler = DBHandler(this,null,null,1)
        listGroups  = emptyList()
        listGroups = listGroups.plus(getString(R.string.loc_unkn))
        listGroups = listGroups.plus(dbHandler.getLocations())
        for (gr in listGroups) {
            addGroup(gr)
        }
        enlist()
    }

    fun searchButton(v: View){enlist()}

    private fun enlist() {
        listClear()
        val dbHandler = DBHandler(this,null,null,1)
        val gameList = dbHandler.listGames(null, findS = "%"+searchInput.text.toString()+"%")
        for (game in gameList){
            if (game.location.isNullOrEmpty()){
                fillGroup(0, game)
            }
            else {
                val i = listGroups.indexOf(game.location!!)
                fillGroup(i, game)
            }
        }
    }

    private fun listClear() {
        for (lay in listGroupContents) {
            lay.removeAllViews()
        }
    }

    private fun addGroup(name: String) {
        val group = TextView(this)
        val content = TableLayout(this)
        group.text = name
        group.gravity = Gravity.CENTER_HORIZONTAL
        group.textSize = 20F
        if (name != getString(R.string.loc_unkn)) {
            group.setOnClickListener {
                val db = DBHandler(this, null, null, 1)
                if (db.isLocationEmpty(name)) {
                    val builder: AlertDialog.Builder = AlertDialog.Builder(this)
                    builder.setTitle(name)
                    val msg = TextView(this)
                    msg.text = getString(R.string.confirm_deleete)
                    builder.setView(msg)
                    builder.setPositiveButton(getString(R.string.Delete), DialogInterface.OnClickListener { dialog, which ->
                        val db = DBHandler(this, null, null, 1)
                        db.deleteLocation(name)

                        listLayout.removeView(group)
                        listLayout.removeView(content)

                        listGroupContents = listGroupContents.minus( listGroupContents[listGroups.indexOf(name)] )
                        listGroups = listGroups.minus(name)

                        enlist()
                    })
                    builder.setNegativeButton(R.string.cancel, DialogInterface.OnClickListener { dialog, which -> dialog.cancel() })
                    builder.show()
                }
            }
        }
        listLayout.addView(group)

        listGroupContents = listGroupContents.plus(content)
        listLayout.addView(content)
    }

    private fun fillGroup(i: Int, game: BoardGame) {
        var groupIdx = i
        if (groupIdx == -1) groupIdx = 0
        val row = TableRow(this)
        row.gravity = Gravity.CENTER
        row.setOnClickListener{ moveGame(game.title) }
        val pic = ImageView(this)
        pic.setPadding(20, 0, 0, 0)
        pic.adjustViewBounds = true
        pic.maxHeight = 150
        pic.maxWidth = 150
        Picasso.get().load(game.thumbnail).into(pic)
        row.addView(pic)
        val title = TextView(this)
        title.textAlignment = View.TEXT_ALIGNMENT_CENTER
        title.text = game.title
        row.addView(title)
        listGroupContents[groupIdx].addView(row)
    }

    private fun moveGame(title: String) {
        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        builder.setTitle("Move game to:")
        val input = Spinner(this)
        input.adapter = ArrayAdapter(this, R.layout.support_simple_spinner_dropdown_item, listGroups)
        builder.setView(input)
        builder.setPositiveButton(R.string.move, DialogInterface.OnClickListener { dialog, which ->
            val newLocName = input.selectedItem.toString()
            val db = DBHandler(this, null, null, 1)
            if (db.changeLocation(title, newLocName)){
                Toast.makeText(this, R.string.updated, Toast.LENGTH_SHORT).show()
                enlist()
            }
            else
                Toast.makeText(this, R.string.error_occur, Toast.LENGTH_SHORT).show()
        })
        builder.setNegativeButton(R.string.cancel, DialogInterface.OnClickListener { dialog, which -> dialog.cancel() })
        builder.show()
    }

    fun createGroup(v: View) {
        val builder: AlertDialog.Builder = AlertDialog.Builder(this)
        builder.setTitle(R.string.new_loc)
        val input = EditText(this)
        builder.setView(input)
        builder.setPositiveButton(R.string.add, DialogInterface.OnClickListener { dialog, which ->
            val newLocName = input.text.toString()
            if (newLocName.isNotBlank()){
                val db = DBHandler(this, null, null, 1)
                if (db.addLocation(newLocName)){
                    Toast.makeText(this, R.string.added, Toast.LENGTH_SHORT).show()
                    listGroups = listGroups.plus(newLocName)
                    addGroup(newLocName)
                    enlist()
                }
                else
                    Toast.makeText(this, R.string.error_occur, Toast.LENGTH_SHORT).show()
            }
        })
        builder.setNegativeButton(R.string.cancel, DialogInterface.OnClickListener { dialog, which -> dialog.cancel() })
        builder.show()
    }
}