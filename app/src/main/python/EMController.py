import time
import psutil
import subprocess
import yaml
from flask import Flask, request, jsonify

app = Flask(__name__)
commit_number = 0
pId = 0


@app.route('/cpu')
def track_cpu():
    # data = request.get_json()
    # if not data or not data.get('pId'):
    #     return jsonify({'error': 'Missing pId in request body'}), 400

    # pId = int(data['pId'])
    process = psutil.Process(pId)
    real_cpu_time = process.cpu_times().user + process.cpu_times().system

    return jsonify({'measurement': real_cpu_time, 'commitNumber': commit_number})


@app.route('/memory')
def track_memory():
    try:
        command = f"cat /proc/{pId}/smaps" + " | awk '/Private_Dirty/ { sum += $2 } END { printf(sum) }'"
        process = subprocess.Popen(command, stdout=subprocess.PIPE, stderr=subprocess.PIPE, shell=True)
        output, error = process.communicate()

        if error:
            return jsonify({'error': f'Failed to execute command: {error.decode()}'}), 500

        output = str(int(output.decode()) / 1000)
        return jsonify({'measurement': output, 'commitNumber': commit_number})

    except Exception as e:
        return jsonify({'error': f'Unexpected error: {str(e)}'}), 500


@app.route('/disk')
def track_disk():
    mbps = -1
    process = psutil.Process(pId)

    while True:
        start = process.io_counters().write_bytes
        print('start: ', start)
        delay = 1
        time.sleep(delay)
        end = process.io_counters().write_bytes
        print('end: ', end)
        megabytes_per_sec_written = (end - start) / ((10 ** 6) * delay)
        print(f"MB/s {megabytes_per_sec_written}.")
        mbps = max(mbps, megabytes_per_sec_written)
        if mbps > 0.05:
            return jsonify({'measurement': mbps, 'commitNumber': commit_number})

    return jsonify({'measurement': -1, 'commitNumber': commit_number})


@app.route('/network')
def track_nw():
    io = psutil.net_io_counters()
    bytes_recv = io.bytes_recv
    data_sum, count = 0, 0
    current_speed = 0
    started = False

    while True:
        time.sleep(1)
        io_2 = psutil.net_io_counters()
        ds = io_2.bytes_recv - bytes_recv
        if ds == 0:
            if started:
                break
            continue
        started = True
        data_sum += ds
        count += 1
        current_speed = (data_sum / count) / 1_000_000
        print(f"Download Speed: {current_speed} MB/s")
        # update the bytes_sent and bytes_recv for next iteration
        bytes_recv = io_2.bytes_recv

    return jsonify({'measurement': current_speed, 'commitNumber': commit_number})


if __name__ == '__main__':
    with open('../../main/resources/application.yml', 'r') as fd:
        data = yaml.safe_load(fd)
        commit_number = data["commit_number"]
    with open('/tmp/pId', 'r') as fd:
        pId = int(fd.readline())
    print("commit number: ", commit_number)
    print("pID: ", pId)
    app.run(debug=True, port=7100)
