
#!/bin/bash

# Navigate to the C# project folder
cd "$(dirname "$0")/.." || exit 1

mkdir -p tests/output

# Build the C# application
dotnet build Employee-Management-System.csproj || exit 1

for input in tests/*.txt; do
    name=$(basename "$input" .txt)

    # Remove employees.csv before each test
    rm -f employees.csv

    # Copy a matching CSV file if one exists
    if [ -f "tests/$name.csv" ]; then
        cp "tests/$name.csv" employees.csv
    fi

    # Run the C# application
    dotnet run --no-build --project Employee-Management-System.csproj < "$input" > "tests/output/$name.out"

    echo "ran $name -> tests/output/$name.out"
done

# Clean up
rm -f employees.csv

echo "All tests completed."
