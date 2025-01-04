from pathlib import Path
import matplotlib.pyplot as plt

#items = ['cpu', 'memory', 'disk', 'network']
nums = range(1,11)
base_dir = str(Path.home()) +  "/Uni Wue/Practical/2023_MP_Nishant_Ingle/results/"
meansDI = list()
cisDI = list()
sdsDI = list()

meansEM = list()
cisEM = list()
sdsEM = list()

result_type = ["direct instrumentation", "ext monitoring"]
for d in result_type:
    # items = ['cpu']
    # items = ['memory']
    # items = ['disk']
    items = ['network']

    parent_dir = base_dir + d

    for item in items:
        print(item)
        for idx in nums:
            master_path =  parent_dir + '/' + str(idx) + '/' + item + '/'
            for prop in ['mean', 'sd', 'ci']:
                l = list()
                curr_path = master_path + prop
                with open(curr_path, 'r') as f:
                    for line in f:
                        l.append(float(line.split()[0]))

                options = {
                    'mean': {"direct instrumentation": meansDI, "ext monitoring": meansEM},
                    'sd': {"direct instrumentation": sdsDI, "ext monitoring": sdsEM},
                    'ci': {"direct instrumentation": cisDI, "ext monitoring": cisEM}
                }
                options[prop][d].extend(l)

graph_save_dir = base_dir + "/graphs/"

"""
# CPU
for d in result_type:
    means, cis = options['mean'][d], options['ci'][d]

    plt.figure(figsize=(12, 6))  # Adjust figure size as needed
    plt.xticks(nums)

    plt.errorbar(range(1, len(means) + 1), means, yerr=cis, fmt='o-', label='Data with Error Bars', color='blue', ecolor='red')
    plt.xlabel("Commit number")
    plt.ylabel("CPU Time (milliseconds)")
    plt.title(d.capitalize() + " CPU Time Measurements (10 Runs)")
    plt.grid(True)  # Add gridlines for readability
    # plt.show()
    plt.savefig(graph_save_dir + 'cpu ' + d)

plt.figure(figsize=(12, 6))  # Adjust figure size as needed
plt.xticks(nums)
plt.xlabel("Commit number")
plt.ylabel("CPU Time (milliseconds)")
plt.title("DI vs EM - CPU Time Measurements (10 Runs)")
plt.plot(nums, options['mean'][result_type[0]], color='blue', label='DI')
plt.plot(nums, options['mean'][result_type[1]], color='pink', label='EM')
plt.grid(True)  # Add gridlines for readability
# plt.show()
plt.legend()
plt.savefig(graph_save_dir + 'cpu di v em')

# Memory

for d in result_type:
    means, cis = options['mean'][d], options['ci'][d]

    plt.figure(figsize=(12, 6))  # Adjust figure size as needed
    plt.xticks(nums)

    plt.errorbar(range(1, len(means) + 1), means, yerr=cis, fmt='o-', label='Data with Error Bars', color='blue', ecolor='red')
    plt.xlabel("Commit number")
    plt.ylabel("Memory (MB)")
    plt.title(d.capitalize() + " Memory Consumption Measurements (10 Runs)")
    plt.grid(True)  # Add gridlines for readability
    # plt.show()
    plt.savefig(graph_save_dir + 'memory ' + d)

plt.figure(figsize=(12, 6))  # Adjust figure size as needed
plt.xticks(nums)
plt.xlabel("Commit number")
plt.ylabel("Memory Consumption (MB)")
plt.title("DI vs EM - Memory Consumption Measurements (10 Runs)")
plt.plot(nums, options['mean'][result_type[0]], color='blue', label='DI')
plt.plot(nums, options['mean'][result_type[1]], color='pink', label='EM')
plt.grid(True)  # Add gridlines for readability
# plt.show()
plt.legend()
plt.savefig(graph_save_dir + 'memory di v em')

# Disk
for d in result_type:
    means, cis = options['mean'][d], options['ci'][d]

    plt.figure(figsize=(12, 6))  # Adjust figure size as needed
    plt.xticks(nums)

    plt.errorbar(range(1, len(means) + 1), means, yerr=cis, fmt='o-', label='Data with Error Bars', color='blue', ecolor='red')
    plt.xlabel("Commit number")
    plt.ylabel("Disk Write Speed (MB/s)")
    plt.title(d.capitalize() + " Disk Speed Measurements (10 Runs)")
    plt.grid(True)  # Add gridlines for readability
    # plt.show()
    plt.savefig(graph_save_dir + 'disk ' + d)

plt.figure(figsize=(12, 6))  # Adjust figure size as needed
plt.xticks(nums)
plt.xlabel("Commit number")
plt.ylabel("Disk Write Speed (MB/s)")
plt.title("DI vs EM - Disk Speed Measurements (10 Runs)")
plt.plot(nums, options['mean'][result_type[0]], color='blue', label='DI')
plt.plot(nums, options['mean'][result_type[1]], color='pink', label='EM')
plt.grid(True)  # Add gridlines for readability
# plt.show()
plt.legend()
plt.savefig(graph_save_dir + 'disk di v em')
"""

# Network
for d in result_type:
    means, cis = options['mean'][d], options['ci'][d]

    plt.figure(figsize=(12, 6))  # Adjust figure size as needed
    plt.xticks(nums)

    plt.errorbar(range(1, len(means) + 1), means, yerr=cis, fmt='o-', label='Data with Error Bars', color='blue', ecolor='red')
    plt.xlabel("Commit number")
    plt.ylabel("Network Download Speed (MB/s)")
    plt.title(d.capitalize() + " Network Speed Measurements (10 Runs)")
    plt.grid(True)  # Add gridlines for readability
    # plt.show()
    plt.savefig(graph_save_dir + 'network ' + d)

plt.figure(figsize=(12, 6))  # Adjust figure size as needed
plt.xticks(nums)
plt.xlabel("Commit number")
plt.ylabel("Network Download Speed (MB/s)")
plt.title("DI vs EM - Network Speed Measurements (10 Runs)")
plt.plot(nums, options['mean'][result_type[0]], color='blue', label='DI')
plt.plot(nums, options['mean'][result_type[1]], color='pink', label='EM')
plt.grid(True)  # Add gridlines for readability
# plt.show()
plt.legend()
plt.savefig(graph_save_dir + 'network di v em')