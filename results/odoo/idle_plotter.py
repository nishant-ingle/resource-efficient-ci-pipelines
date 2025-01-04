import pandas as pd
import matplotlib.pyplot as plt

# Read data from CSV file
file_path = 'proc_idle_odoo_5_10_20_mins.csv'
df = pd.read_csv(file_path)

# Convert units
df['cpu (s)'] = df['cpu (ns)'] / 1e9
df['diskRead (MB)'] = df['diskRead (bytes)'] / (1024 * 1024)
df['duration (min)'] = df['duration'] / 60

# Plot CPU vs Duration
plt.figure(figsize=(14, 6))

plt.subplot(1, 2, 1)
plt.plot(df['duration (min)'], df['cpu (s)'], marker='o', linestyle='-')
plt.xlabel('Duration (minutes)')
plt.ylabel('CPU Time (seconds)')
plt.xticks([5, 10, 15, 20])
plt.title('Idle CPU Time')

# Plot Disk Read vs Duration
plt.subplot(1, 2, 2)
plt.plot(df['duration (min)'], df['diskRead (MB)'], marker='o', linestyle='-', color='orange')
plt.xlabel('Duration (minutes)')
plt.ylabel('Disk Read (MB)')
plt.xticks([5, 10, 15, 20])
plt.title('Disk Read vs Duration')

# Show the plots
plt.tight_layout()
plt.show()

