#!/usr/bin/env python3
import sys
import csv
import re

# expression to find words
WORD_RE = re.compile(r"\w+")

def main():
    csv_reader = csv.reader(sys.stdin)
    for row in csv_reader:
        if len(row) > 7:  # Check if the row has at least 8 columns 
            review_text = row[7]  # Assuming review text is in column 7 
            words = WORD_RE.findall(review_text.lower())
            for word in words:
                print(f"{word}\t1")

if __name__ == "__main__":
    main()

