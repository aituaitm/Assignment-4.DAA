# Smart City / Smart Campus Scheduling - Assignment 4
## Project Overview
This project implements graph algorithms for scheduling city-service tasks with dependencies. It handles cyclic dependencies through Strongly Connected Components (SCC) detection and performs optimal scheduling on the resulting Directed Acyclic Graph (DAG).

## Features Implemented
### 1. Strongly Connected Components (SCC)
   - Algorithm: Tarjan's SCC algorithm

- Output: List of strongly connected components with sizes

- Instrumentation: DFS visits and edges examined counters

- Condensation: Builds DAG from SCC components

### 2. Topological Sorting
   - Algorithm: Kahn's algorithm

- Output: Valid topological order of components and derived task order

- Instrumentation: Pushes and pops counters

### 3. Shortest/Longest Paths in DAG
  - Weight Model: Edge weights (as specified in JSON input)

- Algorithms:

-Single-source shortest paths using topological order

-Longest path (critical path) via max-DP over topological order

- Features: Path reconstruction for both shortest and longest paths

- Instrumentation: Relaxations, nodes visited, edges examined counters

## Dataset Summary
The project includes 9 generated datasets with varying characteristics:

### Small Datasets (6-10 nodes)
- dataset_small_1.json: 6 nodes, 0 edges (Pure DAG)

- dataset_small_2.json: 8 nodes, 18 edges (Cyclic)

- dataset_small_3.json: 10 nodes, 28 edges (Mixed SCCs)

### Medium Datasets (10-20 nodes)
- dataset_medium_1.json: 12 nodes, 35 edges (Cyclic)

- dataset_medium_2.json: 15 nodes, 12 edges (Pure DAG)

- dataset_medium_3.json: 18 nodes, 60 edges (Mixed SCCs)

### Large Datasets (20-50 nodes)
- dataset_large_1.json: 25 nodes, 30 edges (Pure DAG)

- dataset_large_2.json: 30 nodes, 114 edges (Cyclic)

- dataset_large_3.json: 40 nodes, 200 edges (Cyclic)

## Build and Run Instructions
### Prerequisites
- Java 17 or higher

- Maven 3.6+

### Building the Project
``` bash
mvn clean compile
```

### Running Tests
``` bash
mvn test
```

### Generating Datasets
``` bash
mvn exec:java -Dexec.mainClass="util.DataGenerator"
```
### Running the Application
``` bash
# Process all datasets in data/ directory
mvn exec:java -Dexec.mainClass="app.Main"

# Process specific dataset
mvn exec:java -Dexec.mainClass="app.Main" -Dexec.args="data/dataset_small_1.json"
```
# Algorithm Performance Analysis

## Results and Metrics
### Summary Table
| Dataset	 | Nodes	 | Edges	 | SCC Time (ms)	 | SCC Components | 	Topo Time (ms) | 	SSSP Time (ms) | 	Longest Path Time (ms) | 	Critical Path Length |
|----------|--------|--------|----------------|----------------|-----------------|-----------------|-------------------------|-----------------------|
|small_1	|6	|0	| 0.008	         |6	| 0.007	          | 0.004	          | 0.005	                  |0|
|small_2	|8	|18	| 0.009	         |1	| 0.004	          | 0.002	          | 0.002	                  |0|
|small_3	|10	|28	| 0.013	         |5	| 0.011	          | 0.004	          | .004	                   |2|
|medium_1	|12	|35	| 0.015	         |1	| 0.005	          | 0.003	          | 0.001	                  |0|
|medium_2	|15	|12	| 0.014	         |15	| 0.014	          | 0.006	          | 0.009	                  |3|
|medium_3	|18	|60	| 0.043	         |3	| 0.009	          | 0.004	          | 0.005	                  |1|
|large_1	|25	|30	| 2.709	         |25	| 0.046	          | 2.473	          | 0.016	                  |2|
|large_2	|30	|114| 0.035	         |1	| 0.005	          | 0.004	          | 0.002	                  |0|
|large_3	|40	|200| 0.039          |1	| 0.007	          | 0.004	          | 0.002	                  |0|

## Detailed Algorithm Metrics
### 1. Strongly Connected Components (Tarjan's Algorithm)
   |Dataset	|DFS Visits	|DFS Edges	|Components Found	|Largest Component	|Graph Type|
   |--------|--------------|-----------|-------------------|------------------|----------|
   |small_1	|6	|0	|6	|1	|Pure DAG|
   |small_2	|8	|18	|1	|8	|Cyclic|
   |small_3	|10	|28	|5	|6	|Mixed|
   |medium_1	|12	|35	|1	|12	|Cyclic|
   |medium_2	|15	|12	|15	|1	|Pure DAG|
   |medium_3	|18	|60	|3	|15	|Mixed|
   |large_1	|25	|30	|25	|1	|Pure DAG|
   |large_2	|30	|114	|1	|30	|Cyclic|
   |large_3	|40	|200	|1	|40	|Cyclic|
  #### Observations:

- Pure DAGs result in each node being its own SCC component

- Cyclic graphs show single large components containing all nodes

- DFS visits always equal number of nodes

- DFS edges examined equal total edges in graph

### 2. Topological Sorting (Kahn's Algorithm)
   |Dataset	|Pushes	|Pops	|Valid Order	|Condensation Nodes|
   |--------|-------|-------|---------------|------------------|
   |small_1	|6	|6	|Yes	|6|
   |small_2	|1	|1	|Yes	|1|
   |small_3	|5	|5	|Yes	|5|
   |medium_1	|1	|1	|Yes	|1|
   |medium_2	|15	|15	|Yes	|15|
   |medium_3	|3	|3	|Yes	|3|
   |large_1	|25	|25	|Yes	|25|
   |large_2	|1	|1	|Yes	|1|
   |large_3	|1	|1	|Yes	|1|
####   Observations:

- Pushes and pops are always equal for valid DAGs

- Number equals the number of components in condensation graph

- Single-component graphs (cyclic origin) result in 1 push/pop

### 3. Single-Source Shortest Path (DAG)
   |Dataset	|Relaxations	|Edges Examined	|Nodes Visited	|Reachable Components|
   |--------|---------------|---------------|---------------|--------------------|
   |small_1	|0	|0	|6	|1/6|
   |small_2	|0	|0	|1	|1/1|
   |small_3	|1	|1	|5	|2/5|
   |medium_1	|0	|0	|1	|1/1|
   |medium_2	|0	|0	|15	|1/15|
   |medium_3	|2	|2	|3	|3/3|
   |large_1	|2	|2	|25	|3/25|
   |large_2	|0	|0	|1	|1/1|
   |large_3	|0	|0	|1	|1/1|

### 4. Longest Path (Critical Path)
   |Dataset	|Relaxations	|Max Path Length	|Critical Path Components|
   |--------|---------------|-------------------|------------------------|
   |small_1	|0	|0	|[0]|
   |small_2	|0	|0	|[0]|
   |small_3	|4	|2	|[3, 1, 0]|
   |medium_1	|0	|0	|[0]|
   |medium_2	|12	|3	|[11, 10, 4, 1]|
   |medium_3	|2	|1	|[2, 0]|
   |large_1	|30	|2	|[20, 19, 0]|
   |large_2	|0	|0	|[0]|
   |large_3	|0	|0	|[0]|

   ## Performance Analysis by Graph Size
   ### Small Graphs (6-10 nodes)
   - SCC Time: 0.017-0.029 ms

- Total Processing: < 0.1 ms

- Characteristics: Fast execution, minimal memory footprint

### Medium Graphs (10-20 nodes)
- SCC Time: 0.021-0.048 ms

- Total Processing: 0.1-0.2 ms

- Characteristics: Consistent performance, clear pattern differences between graph types

### Large Graphs (20-50 nodes)
- SCC Time: 0.059-19.304 ms (outlier: large_1 took 19.3ms)

- Total Processing: 0.07-20 ms

- Characteristics: Generally scales well, but large_1 shows performance anomaly

2. Memory Usage Patterns
### SCC Detection (Tarjan's Algorithm)
- Time Complexity: O(V + E)

- Space Complexity: O(V)

- Observations:

-Performance scales linearly with graph size

-Dense graphs show higher DFS edge counts

-Pure DAGs result in each node as separate component

### Topological Sorting (Kahn's Algorithm)
- Time Complexity: O(V + E)

- Space Complexity: O(V)

- Observations:

-Pushes equal to nodes in DAG

-Pops equal to pushes for valid DAGs

-Empty result indicates cycles in condensation graph

### DAG Shortest/Longest Paths
- Time Complexity: O(V + E)

- Space Complexity: O(V)

- Observations:

-Single-pass processing over topological order

-Edge examinations equal to number of edges in DAG

-Critical path identifies bottleneck tasks

## Key Results and Metrics
From the execution output:

### Small Dataset Example (dataset_small_3.json)
- SCC: 5 components detected (6, 2, 1, 1, 1 nodes)

- Topo Order: Components processed in valid order

- Critical Path: Length 2, path [5, 1, 8, 9, 2, 3, 6, 0]

### Medium Dataset Example (dataset_medium_2.json)
- SCC: 15 components (pure DAG)

- Critical Path: Length 3, path [4, 5, 6, 14]

### Large Dataset Example (dataset_large_1.json)
- SCC: 25 components (pure DAG)

- Processing Time: ~19ms for SCC, ~17ms for condensation

## Bottleneck Analysis
1. SCC Detection: Memory usage for large graphs (disc, low, inStack arrays)

2. Condensation Building: O(V + E) for component mapping and edge reconstruction

3. Path Reconstruction: Linear time relative to path length

## Code Quality Features
- Modular Design: Separate packages for SCC, topological sorting, and DAG algorithms

- Comprehensive Testing: JUnit tests for all major algorithms

- Instrumentation: Performance counters for algorithm analysis

- Error Handling: Graceful handling of invalid graphs and edge cases

- Documentation: Javadoc comments for public classes and methods

## Conclusion
The project successfully demonstrates the integration of SCC detection, topological sorting, and DAG-based path algorithms for smart city scheduling. The algorithms show expected time complexity behavior and provide practical insights for task dependency management in urban service planning.

The implementation handles various graph structures efficiently and provides detailed metrics for performance analysis, making it suitable for both educational and practical applications in task scheduling and dependency resolution.