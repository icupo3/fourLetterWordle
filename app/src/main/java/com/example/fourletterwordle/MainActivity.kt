package com.example.fourletterwordle

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
import android.widget.TextView
import android.widget.EditText
import android.util.Log
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.style.BackgroundColorSpan
import kotlin.text.contains
import android.view.View


class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // code goes below here
        var wordToGuess = FourLetterWordList.getRandomFourLetterWord()
        val button = findViewById<Button>(R.id.button)
        var guessCounter = 0
        var checkedGuess = ""
        val guessBox = findViewById<EditText>(R.id.guessBox)
        val firstGuess = findViewById<TextView>(R.id.firstGuess)
        val secondGuess = findViewById<TextView>(R.id.secondGuess)
        val thirdGuess = findViewById<TextView>(R.id.thirdGuess)
        val debugWord = findViewById<TextView>(R.id.debugWordToGuess)

        debugWord.text = wordToGuess
        firstGuess.text = coloredTextSolver("    ", "XXXX")
        secondGuess.text = coloredTextSolver("    ", "XXXX")
        thirdGuess.text = coloredTextSolver("    ", "XXXX")


        button.setOnClickListener {
            if (guessCounter < 3) {
                if(guessBox.text.toString().length == 4) {
                    guessCounter += 1
                    checkedGuess = checkGuess(guessBox.text.toString().uppercase(), wordToGuess)

                    when (guessCounter) {
                        1 -> firstGuess.text =
                            coloredTextSolver(
                                guessBox.text.toString().uppercase(),
                                checkedGuess
                            )
                        2 -> secondGuess.text =
                            coloredTextSolver(
                                guessBox.text.toString().uppercase(),
                                checkedGuess
                            )
                        else -> {
                            thirdGuess.text =
                                coloredTextSolver(
                                    guessBox.text.toString().uppercase(),
                                    checkedGuess
                                )
                            button.text = "RESET"
                            button.setBackgroundColor(Color.GRAY)
                            debugWord.visibility = View.VISIBLE
                        }
                    }
                    if (checkedGuess == "OOOO") {
                        guessCounter = 3
                        debugWord.visibility = View.VISIBLE
                        button.text = "RESET"
                        button.setBackgroundColor(Color.GRAY)
                    }
                    guessBox.text.clear()
                    }
                }
            else { // other reset stuff happens here
                guessCounter = 0
                wordToGuess = FourLetterWordList.getRandomFourLetterWord()
                debugWord.visibility = View.INVISIBLE
                debugWord.text = wordToGuess
                button.text = "GUESS"
                button.setBackgroundColor(Color.GREEN)
                firstGuess.text = coloredTextSolver("    ", "XXXX")
                secondGuess.text = coloredTextSolver("    ", "XXXX")
                thirdGuess.text = coloredTextSolver("    ", "XXXX")
                guessBox.text.clear()
            }
        }
    }
    /**
     * Parameters / Fields:
     *   wordToGuess : String - the target word the user is trying to guess
     *   guess : String - what the user entered as their guess
     *
     * Returns a String of 'O', '+', and 'X', where:
     *   'O' represents the right letter in the right place
     *   '+' represents the right letter in the wrong place
     *   'X' represents a letter not in the target word
     *
     *   the provided code was so bootycheeks
     */
    private fun checkGuess(guess: String, wordToGuess: String) : String {
        var result = "XXXX"
        val mapOfWord = wordToGuess.groupingBy { it.toString() }.eachCount().toMutableMap()
        for (i in 0..3) {
            if (guess[i] == wordToGuess[i]) {
                result = result.replaceRange(i, i+1, "O")
                mapOfWord[guess[i].toString()] = mapOfWord.getOrElse(guess[i].toString()) { 0 } - 1
            }
        }
        for (i in 0..3) {
            if (mapOfWord.getOrElse(guess[i].toString()) { 0 } > 0 && guess[i] in wordToGuess && result[i].toString() != "O") {
                result = result.replaceRange(i, i+1, "+")
                mapOfWord[guess[i].toString()] = mapOfWord.getOrElse(guess[i].toString()) { 0 } - 1
            }
        }
        return result
    }

    fun coloredTextSolver(inputStr: String, correctnessMap: String) : SpannableString {
        val goodString = " $inputStr "
        val solvedSpan = SpannableString(goodString)
        for (i in 0..3) {
            if (correctnessMap[i].uppercaseChar() == 'O') {
                solvedSpan.setSpan(
                    BackgroundColorSpan(Color.GREEN),
                    i+1, i+2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            else if (correctnessMap[i].uppercaseChar() == '+') {
                solvedSpan.setSpan(
                    BackgroundColorSpan(Color.YELLOW),
                    i+1, i+2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            else {
                solvedSpan.setSpan(
                    BackgroundColorSpan(Color.LTGRAY),
                    i+1, i+2, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        }
        return solvedSpan
    }
    // code goes above here
}