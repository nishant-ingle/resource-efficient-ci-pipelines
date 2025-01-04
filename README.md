# CI Pipeline to track Resource Efficiency

Documents, code and results related to an experiment that introduces a CI Pipeline that keeps track of resource(CPU, memory, disk and network) usage over time.

## About the application

The System under test is a Spring Boot web application having 4 APIs which when hit
increase the respective resource consumption. Intensity of the resource load depends
upon the configuration file application.yml.

Currently, the generated graphs are stored in results/graphs.

## Approach

Direct Instrumentation

Measure resource usage over multiple commits by directly modifying the application code.
Store the data in text files and use matplotlib to plot graphs describing the usage change over time.

External Monitoring

Monitor the process resource usage using pid of the process as input to external tools.
Ideally, these results should be very close to the direct instrumentation results,
but practically they are expected to have a slight noise compared to the direct instrumentation results.

# Case Study

GSON an open-source library is tested for CPU and memory consumption
over 6 major releases.

Graphs can be found under results/graphs.