from pathlib import Path
import matplotlib.pyplot as plt

releases = list(('v2.0', 'v2.3', 'v2.5', 'v2.7', 'v2.9.0', 'v2.11.0'))
base_dir = str(Path.home()) +  "/Uni Wue/Practical/2023_MP_Nishant_Ingle/results/"
graph_save_dir = base_dir + "/graphs/"

# CPU
meansC = [152.0612244897959, 169.73333333333332, 173.31666666666666, 173.48333333333332, 120.76666666666667, 122.61666666666666]
cisC = [10.168343031192443, 10.374784241529742, 12.372820732916518, 11.373105576591826, 11.503305882320186, 11.690433334165707]

plt.figure(figsize=(12, 6))  # Adjust figure size as needed
plt.errorbar(releases, meansC, yerr=cisC, fmt='o-', label='Data with Error Bars', color='blue', ecolor='red')
plt.xlabel("Releases")
plt.ylabel("CPU Time (milliseconds)")
plt.title("Case study - CPU Time Measurements (6 releases)")
plt.grid(True)  # Add gridlines for readability
# plt.show()
plt.savefig(graph_save_dir + 'cpu ' + 'case study')

# Memory
meansM = [29.10256752, 46.26797346666667, 43.249623066666686, 43.37292586666668, 42.355981599999986, 42.23374186666669]
cisM = [1.1631652524070177, 2.87967150304189, 4.26355566122057, 3.796608994640945, 2.537288095455266, 2.3582658778849086]
plt.figure(figsize=(12, 6))  # Adjust figure size as needed
plt.errorbar(releases, meansM, yerr=cisM, fmt='o-', label='Data with Error Bars', color='blue', ecolor='red')
plt.xlabel("Releases")
plt.ylabel("Memory Consumption (MB)")
plt.title("Case study - Memory Consumption (6 releases)")
plt.grid(True)  # Add gridlines for readability
# plt.show()
plt.savefig(graph_save_dir + 'memory ' + 'case study')

# Throughput
meansM = [378.95, 296.4, 317.1, 325.45, 425.6, 448.1]
cisM = [20.958944534494098, 15.635837809340439, 24.33796014459716, 21.105068490767803, 44.09520862860272, 38.765906464314746]
plt.figure(figsize=(12, 6))  # Adjust figure size as needed
plt.errorbar(releases, meansM, yerr=cisM, fmt='o-', label='Data with Error Bars', color='blue', ecolor='red')
plt.xlabel("Releases")
plt.ylabel("Throughput (#files deserialized per min, one file size = 19MB)")
plt.title("Case study - Throughput (6 releases)")
plt.grid(True)  # Add gridlines for readability
# plt.show()
plt.savefig(graph_save_dir + 'throughput ' + 'case study')