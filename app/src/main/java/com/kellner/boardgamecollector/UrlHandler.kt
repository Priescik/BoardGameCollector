package com.kellner.boardgamecollector

import android.content.Context
import android.os.AsyncTask
import android.util.Log
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.net.MalformedURLException
import java.net.URL
import javax.xml.parsers.DocumentBuilderFactory

open class UrlHandler(
        var link: String,
        var context: Context,
        private val fileName: String) : AsyncTask<String, Int, String>() {

    private val filesDir: String = context.filesDir.path

    override fun doInBackground(vararg s: String?): String {
        try {
            val url = URL(link)
            val connection = url.openConnection()
            connection.connect()
            val lengthOfFile = connection.contentLength
            val isStream = url.openStream()
            val testDirectory = File("$filesDir/XML")
            if (!testDirectory.exists()) testDirectory.mkdir()
            val fos = FileOutputStream("$testDirectory/$fileName")
            val data = ByteArray(1024)
            var count: Int
            var total: Long = 0
            var progress = 0
            count = isStream.read(data)
            while (count != -1) {
                total += count.toLong()
                val progressTemp = total.toInt()*100/lengthOfFile
                if (progressTemp%10==0 && progress != progressTemp) {
                    progress = progressTemp
                }
                fos.write(data,0,count)
                count = isStream.read(data)
            }
            isStream.close()
            fos.close()
        } catch (e: MalformedURLException) {
            return "Malformed URL"
        } catch (e: FileNotFoundException) {
            return "File not found"
        } catch (e: IOException) {
            return "IO Exception"
        }
        return "success"
    }

    fun readXml(): List<BoardGame> {

        val inDir = File(filesDir, "XML")
        var boardGames: List<BoardGame> = emptyList()

        if (inDir.exists()) {
            val file = File(inDir, fileName)
            if (file.exists()) {
                val xmlDoc: Document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                xmlDoc.documentElement.normalize()
                val items: NodeList = xmlDoc.getElementsByTagName("item")
                for (i in 0 until items.length) {
                    val itemNode: Node = items.item(i)
                    if (itemNode.nodeType == Node.ELEMENT_NODE) {
                        val elem = itemNode as Element

                        val currentGame = BoardGame()
                        currentGame.type = when (elem.getAttribute("type")){
                            "boardgameexpansion" -> context.getString(R.string.expansion)
                            "boardgame" -> context.getString(R.string.board_game)
                            else -> elem.getAttribute("type")
                        }
                        currentGame.bggID = elem.getAttribute("id").toInt()

                        val children = elem.childNodes
                        for (j in 0 until children.length) {
                            val node = children.item(j)
                            if (node is Element) {
                                when (node.nodeName) {
                                    "image" -> currentGame.picture = node.textContent
                                    "thumbnail" -> currentGame.thumbnail = node.textContent
                                    "name" -> {
                                        currentGame.title = node.getAttribute("value")
                                        if (node.getAttribute("type") == "primary")
                                            currentGame.originalTitle = node.getAttribute("value")
                                    }
                                    "yearpublished" -> currentGame.year = node.getAttribute("value").toInt()
                                    "description" -> currentGame.description = clearDescription( node.textContent.replace("&#10;&#10;", "&#10;").replace("&#10;", "\n") )
                                    "statistics" -> {
                                        val rankNodes = node.getElementsByTagName("rank")
                                        for (i in 0 until rankNodes.length){
                                            val rankN = rankNodes.item(i) as Element
                                            if (rankN.getAttribute("name") == "boardgame" && rankN.getAttribute("value") != "Not Ranked")
                                                currentGame.currentRanking = rankN.getAttribute("value").toInt()
                                        }
                                    }
                                    "link" -> {
                                        when (node.getAttribute("type")) {
                                            "boardgamedesigner" -> currentGame.designers = currentGame.designers.plus(node.getAttribute("value"))
                                            "boardgameartist" -> currentGame.artists = currentGame.artists.plus(node.getAttribute("value"))
                                            "boardgameexpansion" -> currentGame.parentGame = node.getAttribute("value")
                                        }
                                    }
                                }

                            }
                        }
                        boardGames = boardGames.plus(currentGame)
                    }
                }
            }
        }
        return boardGames
    }

    class IdWithRank(val id: Int) {
        var rank: Int = 0
    }

    fun readImportXml(): List<IdWithRank> {

        val inDir = File(filesDir, "XML")
        var result: List<IdWithRank> = emptyList()

        if (inDir.exists()) {
            val file = File(inDir, fileName)
            if (file.exists()) {
                val xmlDoc: Document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
                xmlDoc.documentElement.normalize()
                val items: NodeList = xmlDoc.getElementsByTagName("item")
                for (i in 0 until items.length) {
                    val itemNode: Node = items.item(i)
                    if (itemNode.nodeType == Node.ELEMENT_NODE) {
                        val elem = itemNode as Element
                        result = result.plus(IdWithRank(elem.getAttribute("objectid").toInt()))

                        val children = elem.childNodes
                        for (j in 0 until children.length) {
                            val node = children.item(j)
                            if (node is Element) {
                                when (node.nodeName) {
                                    "stats" -> {
                                        val rankNodes = node.getElementsByTagName("rank")
                                        for (i in 0 until rankNodes.length){
                                            val rankN = rankNodes.item(i) as Element
                                            if (rankN.getAttribute("name") == "boardgame" && rankN.getAttribute("value") != "Not Ranked")
                                                result.last().rank = rankN.getAttribute("value").toInt()
                                        }
                                    }
                                }
                            }
                        }

                    }
                }
            }
        }
        return result
    }

    private fun clearDescription(s: String): String {
        var result: String = ""
        var clean: Boolean = true
        for (ch in s){
            if (ch == '&')
                clean = false
            if (clean)
                result += ch
            if (ch == ';')
                clean = true
        }
        return result
    }
}