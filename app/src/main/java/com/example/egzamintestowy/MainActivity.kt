package com.example.egzamintestowy

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.egzamintestowy.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val questions = listOf(
        Question("Co to jest polimorfizm w programowaniu obiektowym?",
            listOf(
                "Mechanizm dziedziczenia klas",
                "Możliwość stosowania jednakowego interfejsu do różnych typów obiektów",
                "Technika enkapsulacji danych",
                "Sposób tworzenia instancji klas"
            ), 1),
        Question("Które z poniższych jest strukturą danych LIFO?",
            listOf("Kolejka", "Stos", "Lista", "Graf"), 1),
        Question("Co oznacza skrót SQL?",
            listOf(
                "System Query Language",
                "Structured Query Language",
                "Simple Query Language",
                "Standard Query Language"
            ), 1),
        Question("Który protokół jest używany do bezpiecznego transferu danych w sieci?",
            listOf("HTTP", "FTP", "HTTPS", "SMTP"), 2),
        Question("Co to jest rekurencja?",
            listOf(
                "Pętla wykonująca się w nieskończoność",
                "Funkcja wywołująca samą siebie",
                "Mechanizm dziedziczenia",
                "Rodzaj algorytmu sortowania"
            ), 1),
        Question("Który algorytm sortowania ma złożoność O(n log n) w przypadku średnim?",
            listOf("Bubble Sort", "Insertion Sort", "Quick Sort", "Selection Sort"), 2),
        Question("Co to jest garbage collection?",
            listOf(
                "Usuwanie plików tymczasowych",
                "Automatyczne zarządzanie pamięcią",
                "Optymalizacja kodu",
                "Kompilacja kodu"
            ), 1),
        Question("Jaka jest różnica między '==' a 'equals()' w Javie?",
            listOf(
                "Brak różnicy",
                "'==' porównuje referencje, 'equals()' porównuje wartości",
                "'equals()' porównuje referencje, '==' porównuje wartości",
                "Obie metody działają tak samo dla obiektów"
            ), 1),
        Question("Co to jest interfejs w programowaniu?",
            listOf(
                "Klasa bazowa z implementacją",
                "Kontrakt definiujący metody do implementacji",
                "Prywatna klasa wewnętrzna",
                "Publiczna zmienna klasy"
            ), 1),
        Question("Który wzorzec projektowy zapewnia jeden instancję klasy?",
            listOf("Factory", "Observer", "Singleton", "Decorator"), 2)
    )

    private var currentIndex = 0
    private var score = 0
    private var selectedAnswer = -1
    private var answered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        showQuestion()
        setupButtons()
    }

    private fun showQuestion() {
        answered = false
        selectedAnswer = -1
        val q = questions[currentIndex]
        binding.tvQuestion.text = q.question
        binding.tvProgress.text = "Pytanie ${currentIndex + 1}/${questions.size}"
        binding.progressBar.progress = ((currentIndex.toFloat() / questions.size) * 100).toInt()

        binding.btnA.text = "A) ${q.answers[0]}"
        binding.btnB.text = "B) ${q.answers[1]}"
        binding.btnC.text = "C) ${q.answers[2]}"
        binding.btnD.text = "D) ${q.answers[3]}"

        resetButtonColors()
        binding.btnNext.text = if (currentIndex == questions.size - 1) "Zakończ" else "Następne →"
        binding.tvFeedback.visibility = View.GONE
    }

    private fun setupButtons() {
        val answerButtons = listOf(binding.btnA, binding.btnB, binding.btnC, binding.btnD)
        answerButtons.forEachIndexed { index, button ->
            button.setOnClickListener {
                if (!answered) {
                    selectedAnswer = index
                    resetButtonColors()
                    button.setBackgroundColor(0xFF64B5F6.toInt()) // Niebieskie dla wybranej
                }
            }
        }

        binding.btnNext.setOnClickListener {
            if (selectedAnswer == -1) {
                Toast.makeText(this, "Wybierz odpowiedź!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!answered) {
                answered = true
                checkAnswer()
            } else {
                if (currentIndex < questions.size - 1) {
                    currentIndex++
                    showQuestion()
                } else {
                    showResult()
                }
            }
        }
    }

    private fun checkAnswer() {
        val q = questions[currentIndex]
        val answerButtons = listOf(binding.btnA, binding.btnB, binding.btnC, binding.btnD)

        // Pokaż poprawną odpowiedź na zielono
        answerButtons[q.correctIndex].setBackgroundColor(0xFF66BB6A.toInt())

        if (selectedAnswer == q.correctIndex) {
            score++
            binding.tvFeedback.text = "✅ Poprawnie!"
            binding.tvFeedback.setTextColor(0xFF2E7D32.toInt())
        } else {
            // Pokaż błędną na czerwono
            answerButtons[selectedAnswer].setBackgroundColor(0xFFEF5350.toInt())
            binding.tvFeedback.text = "❌ Błąd! Poprawna: ${('A' + q.correctIndex)}"
            binding.tvFeedback.setTextColor(0xFFC62828.toInt())
        }
        binding.tvFeedback.visibility = View.VISIBLE
        binding.tvScore.text = "Wynik: $score/${currentIndex + 1}"
    }

    private fun resetButtonColors() {
        val color = 0xFF1565C0.toInt()
        binding.btnA.setBackgroundColor(color)
        binding.btnB.setBackgroundColor(color)
        binding.btnC.setBackgroundColor(color)
        binding.btnD.setBackgroundColor(color)
    }

    private fun showResult() {
        binding.layoutQuiz.visibility = View.GONE
        binding.layoutResult.visibility = View.VISIBLE
        binding.tvFinalScore.text = "$score/${questions.size}"
        binding.tvFinalPercent.text = "${(score * 100 / questions.size)}%"
        binding.tvFinalMessage.text = when {
            score == questions.size -> "🏆 Doskonały wynik! Perfekcja!"
            score >= questions.size * 0.8 -> "⭐ Świetnie! Bardzo dobry wynik!"
            score >= questions.size * 0.6 -> "👍 Dobrze! Możesz jeszcze lepiej!"
            score >= questions.size * 0.4 -> "📚 Jeszcze trochę nauki i dasz radę!"
            else -> "💪 Nie poddawaj się! Spróbuj ponownie!"
        }

        binding.btnRestart.setOnClickListener {
            currentIndex = 0
            score = 0
            selectedAnswer = -1
            answered = false
            binding.layoutQuiz.visibility = View.VISIBLE
            binding.layoutResult.visibility = View.GONE
            showQuestion()
        }
    }

    data class Question(
        val question: String,
        val answers: List<String>,
        val correctIndex: Int
    )
}
