import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;

public class FlashcardQuizApp{
    public static void main(String[] args) throws IOException {
        int port = 8081;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new QuizHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("✅ Quiz Web App running at http://localhost:" + port);
    }

    static class QuizHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String html = """
                    <!DOCTYPE html>
                    <html lang="en">
                    <head>
                        <meta charset="UTF-8">
                        <meta name="viewport" content="width=device-width, initial-scale=1.0">
                        <title>Java Quiz Web App</title>
                        <style>
                            body {
                                font-family: Arial, sans-serif;
                                background: linear-gradient(to right, #4facfe, #00f2fe);
                                color: #fff;
                                display: flex;
                                justify-content: center;
                                align-items: center;
                                height: 100vh;
                                margin: 0;
                            }
                            .container {
                                background: rgba(0,0,0,0.5);
                                padding: 30px;
                                border-radius: 20px;
                                width: 400px;
                                box-shadow: 0 0 20px rgba(0,0,0,0.3);
                            }
                            h2 {
                                text-align: center;
                            }
                            button {
                                display: block;
                                width: 100%;
                                margin-top: 10px;
                                padding: 10px;
                                border: none;
                                border-radius: 8px;
                                font-size: 16px;
                                background: #00c6ff;
                                color: white;
                                cursor: pointer;
                                transition: 0.3s;
                            }
                            button:hover {
                                background: #0072ff;
                            }
                            .question {
                                margin-bottom: 15px;
                                font-size: 18px;
                            }
                        </style>
                    </head>
                    <body>
                        <div class="container">
                            <h2>🧠 Java MCQ Quiz</h2>
                            <div id="quiz"></div>
                            <button id="nextBtn">Next Question</button>
                        </div>

                        <script>
                            const questions = [
                                {
                                    question: "1️⃣ Which of these is not a Java keyword?",
                                    options: ["class", "interface", "unsigned", "extends"],
                                    answer: 2
                                },
                                {
                                    question: "2️⃣ What is the default value of an int variable in Java?",
                                    options: ["0", "null", "undefined", "1"],
                                    answer: 0
                                },
                                {
                                    question: "3️⃣ Which method is the entry point of a Java program?",
                                    options: ["start()", "run()", "main()", "init()"],
                                    answer: 2
                                },
                                {
                                    question: "4️⃣ What does JVM stand for?",
                                    options: ["Java Virtual Machine", "Java Visual Model", "Joint Virtual Method", "None of the above"],
                                    answer: 0
                                }
                            ];

                            let current = 0;
                            let score = 0;
                            const quizDiv = document.getElementById('quiz');
                            const nextBtn = document.getElementById('nextBtn');

                            function loadQuestion() {
                                const q = questions[current];
                                quizDiv.innerHTML = `
                                    <div class='question'>${q.question}</div>
                                    ${q.options.map((opt, i) => `
                                        <button onclick='checkAnswer(${i})'>${opt}</button>
                                    `).join('')}
                                `;
                            }

                            function checkAnswer(i) {
                                const correct = questions[current].answer;
                                if (i === correct) {
                                    score++;
                                    alert("✅ Correct!");
                                } else {
                                    alert("❌ Wrong! Correct: " + questions[current].options[correct]);
                                }
                                nextBtn.disabled = false;
                            }

                            nextBtn.addEventListener('click', () => {
                                current++;
                                if (current < questions.length) {
                                    loadQuestion();
                                    nextBtn.disabled = true;
                                } else {
                                    quizDiv.innerHTML = `
                                        <h3>🎉 Quiz Finished!</h3>
                                        <p>Your Score: ${score} / ${questions.length}</p>
                                    `;
                                    nextBtn.style.display = "none";
                                }
                            });

                            loadQuestion();
                            nextBtn.disabled = true;
                        </script>
                    </body>
                    </html>
                    """;

            exchange.sendResponseHeaders(200, html.getBytes().length);
            OutputStream os = exchange.getResponseBody();
            os.write(html.getBytes());
            os.close();
        }
    }
}
