#!/bin/bash
# Compiles the program and runs every tests/*.txt file as input.
# The output of each run is saved in tests/output/<name>.out
# A test can have a data file tests/<name>.csv. It is copied to employees.csv before the run.
# Run it from anywhere:  bash part2-java/tests/run-tests.sh

cd "$(dirname "$0")/.." || exit 1
mkdir -p out tests/output

javac -d out $(find src/main/java -name '*.java') || exit 1

for input in tests/*.txt; do
    name=$(basename "$input" .txt)
    # Every test starts without a data file, so the tests do not depend on each other.
    rm -f employees.csv
    if [ -f "tests/$name.csv" ]; then
        cp "tests/$name.csv" employees.csv
    fi
    java -cp out com.sait.employee.Application < "$input" > "tests/output/$name.out"
    echo "ran $name -> tests/output/$name.out"
done
rm -f employees.csv
