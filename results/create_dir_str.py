import os

base_dirs = ["direct instrumentation", "ext monitoring"]

for base_dir in base_dirs:
  # Loop through directories 1 to 10
  for dir_num in range(1, 11):
    target_dir = os.path.join(base_dir, str(dir_num))

    # Delete existing content (if any)
    try:
      for root, dirs, files in os.walk(target_dir):
        for f in files:
          os.remove(os.path.join(root, f))
        for d in dirs:
          os.rmdir(os.path.join(root, d))
    except OSError as e:
      print(f"Error cleaning directory {target_dir}: {e}")

    # Create sub-directories
    subdirs = ["memory", "network", "disk", "cpu"]
    for subdir in subdirs:
      os.makedirs(os.path.join(target_dir, subdir), exist_ok=True)

  print("Cleaning and creating sub-directories completed!")

