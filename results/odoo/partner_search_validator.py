import csv
import pandas as pd
import numpy as np
import matplotlib.pyplot as plt

# File names
files = ["apm_pt_s_1.csv", "apm_pt_s_2.csv"]

# Loop through each file and calculate the statistics
for file in files:
    # Load data from the file
    df = pd.read_csv(file, header=None, delimiter=",", quoting=csv.QUOTE_MINIMAL)
    values = df[0].values  # Only keep the first column values i.e. cpu

    # Filter values
    non_zero_values = values[values != 0]
    all_values_with_zeroes = values

    # Calculations excluding zeros
    min_non_zero = np.min(non_zero_values)
    # Not to be confused with count all non-zero values.
    # This will take the count of values where the condition is true.
    count_min_non_zero = np.count_nonzero(non_zero_values == min_non_zero)
    max_non_zero = np.max(non_zero_values)
    avg_non_zero = np.mean(non_zero_values)

    # Calculations including zeros
    min_with_zeroes = np.min(all_values_with_zeroes)
    count_min_with_zeroes = np.count_nonzero(all_values_with_zeroes == min_with_zeroes)
    max_with_zeroes = np.max(all_values_with_zeroes)
    avg_with_zeroes = np.mean(all_values_with_zeroes)
    summation = np.sum(values)

    # Get top 30 values and their indices
    top_30_indices = np.argsort(values)[-30:][::-1]
    top_30_values = values[top_30_indices]
    sorted_indices = np.sort(top_30_indices)
    sorted_values = values[sorted_indices]

    # Print results for the current file
    print(f"\nResults for {file}:")
    print("Excluding zeros:")
    print(f" Min Value: {min_non_zero:,}".replace(",", "_"))
    print(f" Count of Min Value: {count_min_non_zero}")
    print(f" Max Value: {max_non_zero:,}".replace(",", "_"))
    print(f" Average Value: {avg_non_zero:,}".replace(",", "_"))
    print(f"Sum: {summation:,}".replace(",", "_"))

    print("\nTop 30 values and their indices sorted by index:")
    for i, val in zip(sorted_indices, sorted_values):
        print(f"Index: {i:,} Value: {val:,}".replace(",", "_"))

    # print("\nIncluding zeros:")
    # print(f"  Min Value: {min_with_zeroes}")
    # print(f"  Count of Min Value: {count_min_with_zeroes}")
    # print(f"  Max Value: {max_with_zeroes}")
    # print(f"  Average Value: {avg_with_zeroes}")

    print(f"Sum: {summation}")

    count_above_threshold = np.count_nonzero(values > 100_000_000)
    print(f"Count of values above 100_000_000: {count_above_threshold}")

    truncated_values = values[values < 100_000_000]
    plt.figure(figsize=(10, 5))
    plt.plot(range(len(values)), values, marker='o', linestyle='-')
    plt.xlabel('Index')
    plt.ylabel('Value')
    plt.title(f'Line Graph of Values for {file}')
    plt.show()
