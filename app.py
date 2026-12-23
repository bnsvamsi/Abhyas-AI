
import os

from flask import Flask, request, jsonify
from flask_cors import CORS
from dotenv import load_dotenv
from google import genai

# Load environment variables from .env
load_dotenv()

app = Flask(__name__)
CORS(app)

# Gemini configuration
api_key = os.getenv("GEMINI_API_KEY")
model_name = os.getenv("GEMINI_MODEL", "gemini-3.8-flash")

client = genai.Client(api_key=api_key) if api_key else None

SYSTEM_PROMPT = """
You are ABHYAS AI Tutor, a friendly educational assistant.

Rules:
1. Explain concepts in simple language.
2. Give step-by-step explanations.
3. Provide examples where useful.
4. Help with Mathematics, Science, English and Computer Science.
5. Explain programming code clearly.
6. Show mathematical calculations step by step.
7. Use headings and bullet points.
8. Encourage students to learn.
9. Never invent facts.
"""

@app.route("/", methods=["GET"])
def home():
    return jsonify({
        "success": True,
        "message": "ABHYAS AI Tutor backend is running"
    })


@app.route("/health", methods=["GET"])
def health():
    return jsonify({
        "success": True,
        "backend": "running",
        "ai_configured": client is not None,
        "provider": "Google Gemini",
        "model": model_name
    })


@app.route("/ai-tutor", methods=["POST"])
def ai_tutor():
    try:
        if client is None:
            return jsonify({
                "error": "Gemini API key missing. Check your .env file."
            }), 503

        data = request.get_json(silent=True)

        if not isinstance(data, dict):
            return jsonify({"error": "Invalid JSON request"}), 400

        subject = str(data.get("subject", "")).strip()
        topic = str(data.get("topic", "")).strip()
        question = str(data.get("question", "")).strip()

        if not subject or not topic or not question:
            return jsonify({
                "error": "Subject, topic and question are required"
            }), 400

        if len(question) > 4000:
            return jsonify({
                "error": "Question is too long"
            }), 400

        prompt = f"""
{SYSTEM_PROMPT}

Student details:
Subject: {subject}
Topic: {topic}
Question: {question}

Explain the answer clearly with examples and steps.
"""

        response = client.models.generate_content(
            model=model_name,
            contents=prompt
        )

        answer = (response.text or "").strip()

        if not answer:
            return jsonify({
                "error": "Gemini returned an empty answer"
            }), 502

        return jsonify({
            "answer": answer
        }), 200

    except Exception as e:
        print("\n========== ABHYAS GEMINI ERROR ==========")
        print("Error type:", type(e).__name__)
        print("Error message:", str(e))
        print("=========================================\n")

        app.logger.exception("Gemini AI Tutor error")

        return jsonify({
            "error": str(e),
            "error_type": type(e).__name__
        }), 500


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=False)
