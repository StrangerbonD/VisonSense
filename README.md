<h1 align="center">VisionSense <br>Real-Time Object Detection</h1>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-green.svg" alt="Platform: Android">
  <img src="https://img.shields.io/badge/Language-Java-orange.svg" alt="Language: Java">
  <img src="https://img.shields.io/badge/Camera-CameraX-blue.svg" alt="Camera API: CameraX">
  <img src="https://img.shields.io/badge/ML-TensorFlow%20Lite-ff6f00.svg" alt="ML: TensorFlow Lite">
</p>

**VisionSense** is an advanced Android application that uses artificial intelligence to perform real-time object detection directly from your smartphone's camera. It was developed as a **2nd Year, 2nd Semester Project**.

---

##  Screenshots

Here is a glimpse of VisionSense in action:

<div align="center">
  <img src="screenshot5.jpeg" width="18%" alt="App Screenshot 1">
  <img src="screenshot4.jpeg" width="18%" alt="App Screenshot 2">
  <img src="screenshot3.jpeg" width="18%" alt="App Screenshot 3">
  <img src="screenshot2.jpeg" width="18%" alt="App Screenshot 4">
  <img src="screenshot1.jpeg" width="18%" alt="App Screenshot 5">
</div>

---

## Key Features

*   **Real-Time AI Detection**: Uses the `SSD MobileNet V1` TensorFlow Lite model to instantly detect and classify multiple objects in real-time.
*   **Dual Camera Support**: Seamlessly flip between the front (selfie) and back cameras with the tap of a button. The AI automatically adjusts and mirrors bounding boxes for the front camera so everything lines up perfectly.
*   **Live Analytics Dashboard**: A sleek, Material Design dashboard that tracks:
    *   **FPS** (Frames Per Second)
    *   **Inference Time** (AI processing speed in milliseconds)
    *   **Total Detections** 
    *   **Unique Objects** recognized
    *   A scrollable **Detection History** log
*   **Custom Developer Profile**: Built-in splash screen and developer information page.
*   **Modern Architecture**: Fully written in **Java** utilizing Android's modern **CameraX API** for lifecycle-aware, high-performance camera streaming.

---

##  Supported Objects

VisionSense is powered by a model trained on the COCO dataset and is capable of detecting and recognizing **80 different objects** in real-time, including people, vehicles, animals, common household items, and more!

---

##  Technology Stack

*   **Language**: Java
*   **IDE**: Android Studio
*   **Camera API**: CameraX (Core, Camera2, Lifecycle, View)
*   **Machine Learning**: TensorFlow Lite (`tensorflow-lite-support`, `tensorflow-lite-metadata`)
*   **UI Components**: Material Design Components, ConstraintLayout, RecyclerView

---

##  How to Run This Project

1.  **Clone the Repository**:
    ```bash
    git clone https://github.com/strangerbond/VisionSense.git
    ```
2.  **Open in Android Studio**:
    *   Launch Android Studio.
    *   Click on `File > Open` and select the cloned `VisionSense` directory.
3.  **Sync Gradle**:
    *   Wait for Android Studio to index files and sync Gradle.
4.  **Run the App**:
    *   Connect your Android device via USB (ensure USB Debugging is enabled in Developer Options).
    *   Click the green **Run (▶)** button in Android Studio.

---

##  Developer Information

<div align="center">
  <img src="bondhon.jpeg" width="150" style="border-radius:50%;" alt="Bondhon Das">
  
  ### Bondhon Das
  **Student ID**: 20CSE016 <br>
  **Session**: 2020–2021 <br>
  **Department**: Computer Science and Engineering <br>
  **University**: Bangabandhu Sheikh Mujibur Rahman Science and Technology University (BSMRSTU), Gopalganj
</div>

---
