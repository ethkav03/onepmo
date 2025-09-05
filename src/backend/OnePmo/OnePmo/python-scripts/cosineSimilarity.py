from sentence_transformers import SentenceTransformer, util
import json
import os
from datetime import datetime
import csv

model = SentenceTransformer("all-MiniLM-L6-v2")

def cosineSimilarity(text1, text2):
    emb1 = model.encode(text1, convert_to_tensor=True)
    emb2 = model.encode(text2, convert_to_tensor=True)
    return util.cos_sim(emb1, emb2).item()

def actionItemAlignment(items1, items2):
    if not items1 or not items2:
        return 0.0
    totalScore = 0.0
    for i in items1:
        text1 = f"{i['task']} {i['owner']} {i['dueDate']}" # Concat the json fields to a string
        highestScore = 0.0
        for j in items2: # Due to the unknown order of items in the second model we must loop through them all
            text2 = f"{j['task']} {j['owner']} {j['dueDate']}"
            score = cosineSimilarity(text1, text2) # Compare each action item in text2
            highestScore = max(highestScore, score) # Get the highest scoring from the list
        totalScore += highestScore
    return totalScore / len(items1)

def evaluate(summary1, summary2):
    results = {}
    results["topicsDiscussed"] = cosineSimilarity(
        " ".join(summary1.get("topicsDiscussed", ["No topics."])),
        " ".join(summary2.get("topicsDiscussed", ["No topics."]))
    )
    results["decisionsMade"] = cosineSimilarity(
        " ".join(summary1.get("decisionsMade", ["No decisions."])),
        " ".join(summary2.get("decisionsMade", ["No decisions."]))
    )
    results["actionItems"] = actionItemAlignment(
        summary1.get("actionItems", []),
        summary2.get("actionItems", [])
    )
    results["average"] = sum(results.values()) / 3
    return results

# Compare summaries and export to CSV
summary_dir = "../test-results/summaries"
timestamp = datetime.now().strftime("%Y-%m-%d_%H-%M-%S")
output_path = f"../test-results/python-summariser-reports/cosineSimilarityResults-{timestamp}.csv"

with open(output_path, "w", newline="") as csvfile:
    writer = csv.writer(csvfile)
    writer.writerow(["Transcript", "Topics", "Decisions", "Action Items", "Average", "Timestamp"])

    for i in range(1, 11):
        transcript = f"Transcript{i}"
        f1 = os.path.join(summary_dir, f"summary_model1_{transcript}.json")
        f2 = os.path.join(summary_dir, f"summary_model2_{transcript}.json")

        if not os.path.exists(f1) or not os.path.exists(f2):
            print(f"Skipping {transcript}: missing files")
            continue

        with open(f1, "r") as s1, open(f2, "r") as s2:
            summary1 = json.load(s1)
            summary2 = json.load(s2)

        scores = evaluate(summary1, summary2)

        writer.writerow([
            transcript,
            round(scores["topicsDiscussed"], 4), # Round the scores to 4 decimal places
            round(scores["decisionsMade"], 4),
            round(scores["actionItems"], 4),
            round(scores["average"], 4),
            timestamp
        ])

print(f"CSV output saved to: {output_path}")
