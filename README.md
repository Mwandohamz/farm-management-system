# Farm Management System

Console-based farm management system in Java, built for the Goldenlay
Agri Ltd assignment (Farm Management System v1).

## Requirements

- Java 17+ (built and tested on Java 21)

## Build & run

```bash
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out com.goldenlay.farm.Main
```

## Design write-up

See [`DESIGN.md`](DESIGN.md) for the full explanation of the class
hierarchy, design decisions, and how OOP concepts map onto the code.

## Sample output

[`sample-console-output.txt`](sample-console-output.txt) is a full,
scripted console run covering every required operation (adding
animals/crops, restocking and feeding, growing and harvesting,
selling, the farm report) plus deliberate triggers of all three
custom exceptions, and both bonus features (multi-day simulation,
multiple farms).
