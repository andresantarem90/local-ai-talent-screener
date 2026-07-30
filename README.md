#  Local AI Talent Screener & Resume Analyzer

A high-performance, full-stack local web application designed to automatically screen and analyze candidate resumes (CVs) against target job descriptions. The system operates **100% offline**, utilizing local GPU hardware to guarantee total corporate data privacy and eliminate third-party API subscription costs.

---

##  Tech Stack & Architecture

- **Backend:** Native Java (`HttpServer` API mapping core)
- **AI Integration Framework:** LangChain4j (Bridging structural Java code to local inference engines)
- **Local LLM Engine:** Ollama running `qwen2.5:3b` (A lightweight, optimized 3-billion parameter model)
- **Frontend UI:** Modern Semantic HTML5, CSS3 Custom Properties (Dark Mode Theme), and Vanilla Asynchronous JavaScript (`fetch` API)
- **Build System:** Apache Maven

---

##  Key Features

- **Privacy-First Processing:** No resume data or confidential company profiles are ever sent over the internet or shared with external cloud providers.
- **Advanced Prompt Engineering:** Instructs a specialized local system persona to automatically calculate a candidate matching fit score (0-100%) alongside structural technical pros and missing skill gap analysis.
- **Native Server Architecture:** Runs completely independent of bulky framework dependencies for maximum system resource optimization.

---

##  Hardware Setup & Performance Metrics

This project was built and validated on a standard workstation configuration:
- **RAM:** 16 GB
- **Processor:** Intel Core i7
- **Dedicated GPU:** NVIDIA GeForce GTX 1650 (4GB VRAM)
- **Average Inference Runtime:** ~5 to 15 seconds per screening report using local model acceleration.

---

##  How to Run Locally

### Prerequisites
1. Install [Ollama](https://ollama.com) on your local operating system.
2. Download the language model via your command-line interface:
   ```bash
   ollama run qwen2.5:3b
   ```
3. Ensure Java JDK 17+ and Maven are configured in your system environment.

### Execution
1. Clone this repository to your local system environment.
2. Open the project folder in your target IDE (IntelliJ IDEA or VS Code).
3. Run the application through the `Main.java` entry point class.
4. Launch your browser and navigate to the application dashboard: `http://localhost:8080`
