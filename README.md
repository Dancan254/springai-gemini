# Spring AI Gemini Endpoints

This project demonstrates how to use the Google Gemini API with Spring AI for image generation, PDF summarization, and speech-to-text.

## Setup

1.  **Set your Gemini API Key:**

    Before running the application, set your Gemini API key as an environment variable. Replace `YOUR_GEMINI_API_KEY` with your actual key.

    ```bash
    export GEMINI_API_KEY="YOUR_GEMINI_API_KEY"
    ```

2.  **Build and Run the Application:**

    Navigate to the root directory of the project in your terminal and run the application using Maven:

    ```bash
    ./mvnw spring-boot:run
    ```

    The application will typically start on `http://localhost:8080`.

## Endpoints

### 1. Image Generation

*   **Description:** Generates an image based on the provided prompt.
*   **URL:** `http://localhost:8080/image/generate`
*   **Method:** `GET`
*   **Parameters:**
    *   `prompt` (optional, `String`): The description of the image to generate. Defaults to "Robot holding a red skateboard".
*   **Example `curl` command:**

    ```bash
    curl "http://localhost:8080/image/generate?prompt=A%20cat%20playing%20guitar"
    ```

### 2. Chat with Gemini

*   **Description:** Initiates a chat with the Gemini model.
*   **URL:** `http://localhost:8080/chat`
*   **Method:** `GET`
*   **Parameters:**
    *   `question` (optional, `String`): The question or prompt for the chat.
*   **Example `curl` command:**

    ```bash
    curl "http://localhost:8080/chat?question=Hello%20Gemini"
    ```

### 3. PDF Upload and Summarization

*   **Description:** Uploads a PDF document and then summarizes its content.
*   **Upload URL:** `http://localhost:8080/rag/upload-pdf`
*   **Upload Method:** `POST`
*   **Upload Parameters:**
    *   `file` (required, `MultipartFile`): The PDF file to upload.
*   **Upload Example `curl` command:**

    ```bash
    curl -X POST -F "file=@/path/to/your/document.pdf" http://localhost:8080/rag/upload-pdf
    ```

*   **Summarization URL:** `http://localhost:8080/rag/summarize-document`
*   **Summarization Method:** `GET`
*   **Summarization Parameters:** `documentId` (required, `String`), `prompt` (optional, defaults to "Summarize this document")
*   **Summarization Example `curl` command:**

    ```bash
    curl "http://localhost:8080/rag/summarize-document?documentId=YOUR_DOCUMENT_ID&prompt=Summarize%20this%20document"
    ```

### 4. Speech-to-Text

*   **Description:** Converts the provided text into speech (audio data). The output will be a JSON string containing base64 encoded PCM audio.
*   **URL:** `http://localhost:8080/audiotext/generate-speech`
*   **Method:** `GET`
*   **Parameters:** `text` (optional, defaults to "Say cheerfully: Have a wonderful day!")
*   **Example `curl` command:**

    ```bash
    curl "http://localhost:8080/audiotext/generate-speech?text=Hello%20world"
    ```

    The audio will be saved directly as `output.wav` in your project root.
