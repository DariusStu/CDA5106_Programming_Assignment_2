Machine Problem 2 — Branch Prediction Simulator

This project implements multiple branch prediction algorithms, including Smith n-bit, Bimodal, GShare, and a Hybrid Predictor, as part of the CDA 5106: Advanced Computer Architecture course (Spring 2022).
The simulator was implemented in Java 8 and tested on Ubuntu 18.04 and Ubuntu 20.04.

## **📁 Project Structure**

```
CDA5106_Programming_Assignment_2/
│
├── sample_makefile_for_java/
│   ├── Makefile
│   ├── *.java
│   └── *.class                # generated after running `make`
│
├── traces/                    # branch trace input files
│   └── *.txt
│
├── validation_runs/           # sample runs & verification data
│
├── graphs.xlsx                # misprediction statistics & plots
├── MP2_Instructions.pdf       # official assignment instructions
├── project2.zip               # zipped project submission (original)
├── README.md                  # main documentation (this file)
│
├── report.pdf                 # project report (PDF)
│
└── sample-cover-page.doc      # provided cover page template
```

---

## **🛠️ Build Instructions**

Navigate into the Java directory containing the Makefile:

```bash
cd sample_makefile_for_java
```

Compile the project:

```bash
make
```

This generates all required `.class` files.

---

## **▶️ Running the Simulator**

Run any of the following commands depending on the branch predictor:

### **Smith Predictor**

```bash
java sim smith <B> <tracefile.txt>
```

### **Bimodal Predictor**

```bash
java sim bimodal <M> <tracefile.txt>
```

### **GShare Predictor**

```bash
java sim gshare <M> <N> <tracefile.txt>
```

### **Hybrid Predictor**

```bash
java sim hybrid <K> <M1> <N> <M2> <tracefile.txt>
```

All output is printed directly to the **terminal**.

---

## **📘 Input Parameter Definitions**

| Parameter | Description                                         |
| --------- | --------------------------------------------------- |
| **B**     | Number of counter bits for Smith prediction         |
| **M**     | Number of low-order PC bits for table indexing      |
| **M1**    | Bimodal table M value (Hybrid predictor)            |
| **M2**    | GShare table M value (Hybrid predictor)             |
| **N**     | Number of bits in the global history register (GHR) |
| **K**     | Number of PC bits used to index the chooser table   |

---

## **📊 Additional Resources**

- **graphs.xlsx** contains plotted misprediction rates for all predictors
- **MP2_Instructions.pdf** provides the official problem specification
- **report.pdf** includes analysis, screenshots, and full written results

---

## **📎 Notes**

- Code must be compiled with **Java 8**
- Ensure your trace file format matches the expected (PC + branch outcome) structure
- The output matches the format required by the original CDA 5106 assignment

---
