package com.example.calculator2

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import net.objecthunter.exp4j.ExpressionBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult : TextView

    // Represent whether the lastly pressed key is numeric or not
    var lastNumeric: Boolean = false

    // Represent whether AC is pressed
    var firstClear: Boolean = true

    // Represent that current state is in error or not
    var stateError: Boolean = false

    // If true, do not allow to add another DOT
    var lastDot: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        tvResult = findViewById<TextView>(R.id.tvResult)

    }

    fun onDigit(view: View) {
        if(firstClear){
            tvResult.text = ""
        }
        firstClear = false
        if (stateError) {
            // If current state is Error, replace the error message
            tvResult.text = (view as Button).text
            stateError = false
        } else {
            // If not, already there is a valid expression so append to it
            tvResult.append((view as Button).text)
        }
        // Set the flag
        lastNumeric = true
    }

    fun onDecimalPoint(view: View) {
        if (lastNumeric && !stateError && !lastDot) {
            tvResult.append(".")
            lastNumeric = false
            lastDot = true
        }
    }

    fun onOperator(view: View) {
        if (lastNumeric && !stateError) {
            tvResult.append((view as Button).text)
            lastNumeric = false
            lastDot = false    // Reset the DOT flag
        }
    }

    fun onClear(view: View) {
        this.tvResult.text = "0"
        lastNumeric = false
        stateError = false
        lastDot = false
        firstClear = true
    }

    fun onBackspace(view: View) {
        if(tvResult.text.isNotEmpty()){
            val d = tvResult.text.length
            tvResult.text = tvResult.text.substring (0,d - 1)
        }
        lastNumeric = false
        stateError = false
        lastDot = false
    }


    fun onEqual(view: View) {
        // If the current state is error, nothing to do.
        // If the last input is a number only, solution can be found.
        if (lastNumeric && !stateError) {
            // Read the expression
            val txt = tvResult.text.toString()

            //dot is used
            var containsDot = false

            // Create an Expression (A class from exp4j library)
            val expression = ExpressionBuilder(txt).build()

            if (txt.contains('.')){
                containsDot = true
            }

            try {
                // Calculate the result and display
                val result = expression.evaluate()

                if(txt.contains('/')){
                    tvResult.text = result.toString()
                }
                else if (!containsDot){
                    tvResult.text = result.toInt().toString()
                }
                else{
                    tvResult.text = result.toString()
                }
                lastDot = true // Result contains a dot
            } catch (ex: ArithmeticException) {
                // Display an error message
                tvResult.text = "Error"
                stateError = true
                lastNumeric = false
            }
        }
    }
}