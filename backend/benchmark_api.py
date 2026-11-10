import time
import requests
import json
import statistics

# Configuration
BASE_URL = "http://localhost:8080/api"
# Assuming we have a JWT token or auth is disabled/mocked for this test
# If auth is required, we need a way to get a token.
# For now, we will assume we can hit endpoints. If 401/403, we will see it in the output.
HEADERS = {
    "Content-Type": "application/json",
    # "Authorization": "Bearer YOUR_TOKEN_HERE" 
}

def benchmark_endpoint(name, url, method="GET", data=None, iterations=10):
    print(f"Benchmarking {name} ({url})...")
    times = []
    success_count = 0
    
    for i in range(iterations):
        start = time.time()
        try:
            if method == "GET":
                response = requests.get(url, headers=HEADERS)
            elif method == "POST":
                response = requests.post(url, headers=HEADERS, json=data)
            
            duration = (time.time() - start) * 1000 # ms
            
            if response.status_code < 400:
                times.append(duration)
                success_count += 1
            else:
                print(f"  Request {i+1} failed with status {response.status_code}")
        except Exception as e:
            print(f"  Request {i+1} failed with error: {e}")

    if times:
        avg_time = statistics.mean(times)
        p95_time = statistics.quantiles(times, n=20)[18] if len(times) >= 20 else max(times)
        print(f"  Results for {name}:")
        print(f"    Avg: {avg_time:.2f} ms")
        print(f"    Min: {min(times):.2f} ms")
        print(f"    Max: {max(times):.2f} ms")
        print(f"    Success Rate: {success_count}/{iterations}")
    else:
        print(f"  No successful requests for {name}")

def main():
    print("Starting Benchmark...")
    
    # Endpoints to test (AdvancedHealthStatsController)
    # These are the ones we plan to optimize
    benchmark_endpoint("Stats by Age Group", f"{BASE_URL}/advanced-stats/age-group/60+")
    benchmark_endpoint("Grid Stats", f"{BASE_URL}/advanced-stats/grid-status")
    benchmark_endpoint("Abnormal Indicators", f"{BASE_URL}/advanced-stats/abnormal-indicators")
    benchmark_endpoint("Issue Type Stats", f"{BASE_URL}/advanced-stats/issue-type/GENERAL")

if __name__ == "__main__":
    main()
