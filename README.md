# Cricket Pressure Score

A Java program that scores, from 2 to 9, how much pressure each batter is under on every ball of a T20 chase.

## The Problem

Cricket is the 2nd biggest sport in the world, and ever so often a T20 match has a moment where one batter is carrying the whole game on his shoulders. Everyone calls it "pressure", but this pressure cannot be quantified. Whatever exists is only for the whole team, which does not give us workable data.

This project scores each batter separately, against his own career strike rate, so the two batters at the crease have different numbers. The goal is to eventually collect data using this pressure score to set targets for example - "If this batter doesn't score a boundary in the next 3 balls, the chance of getting him out on the 4th ball is 74%".

## How It Works

![System diagram](docs/System%20Diagram.png)

The program replays a chase one delivery at a time from a CSV file. For each ball it:

1. Updates the team's runs, wickets and legal balls.
2. Updates the **pressure bucket** of the batter who faced the ball: a running total of how many runs he is behind the pace his career strike rate predicts. It builds on dot balls, drains more slowly on boundaries, fades with a 0.95 decay each ball, and only starts moving on his second ball.
3. Computes a **situation multiplier** (1.0 to 2.0) from the required rate, wickets lost and balls left.
4. Combines them with the **stakes multiplier** for the match into a score from 2 to 9. The scale is 1 to 10, but 1 and 10 are never used as I personally believe that extremes in any sport can never be seen in reality. The score shown is for the batter about to face the next ball.

Each batter has his own bucket because the same ball means different things to different players: two dot balls matter more to a batter whose career strike rate is 137 than to one whose rate is 110. The situation term exists because a batter who has just walked in has an empty bucket but can still be in the tensest moment of the game, like a new batter at 16 needed off 5.

Stakes tiers (`data/stakes.json`): 0.9 bilateral series or dead rubber game, 1.0 league or group stage, 1.1 knockout or must-win league game, 1.2 final or semi-final. An optional `rivalry` flag adds 0.1.

### Tuning constants

All were tuned against one match (Kohli vs Pakistan, T20 World Cup 2022) so that the final overs score near 8 to 9 and the early overs near 2.

| Constant | Value | Where |
|---|---|---|
| Bucket decay | 0.95 per ball | `PressureBucket` |
| Weight on runs ahead of pace | 0.5 | `PressureBucket` |
| Situation weights (rate / wickets / balls left) | 0.5 / 0.3 / 0.2 | `SituationMultiplier` |
| Par rate | 9.0 runs per over | `SituationMultiplier` |
| Points per bucket unit | 0.05 | `PressureScore` |
| Situation weight | 6.2 | `PressureScore` |
| Default career strike rate | 135.0 | `data/baselines.json` |

The default strike rate is 135 because it is a typical T20 rate. The par rate is 9.0 runs an over (a strike rate of 150) because I tuned it so that the first balls of a chase aren’t scored as pressured before there’s any data.

## Tech Stack

- Java 11 or newer (developed on Java 25)
- Gson 2.11.0 to read the JSON files
- JSON files for stakes and baselines, a CSV file for deliveries
- Cricket Data API (cricketdata.org), used once by hand to look up Kohli's career T20 record (4,188 runs off 3,056 balls, strike rate 137.05)

## Setup

```
git clone https://github.com/ARDHYA-X/cricket-pressure-score.git
cd cricket-pressure-score
mkdir lib
curl -L -o lib/gson-2.11.0.jar https://repo1.maven.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.jar
javac -cp lib/gson-2.11.0.jar -d out src/*.java tests/*.java
java -cp out:lib/gson-2.11.0.jar Main
```

On Windows (PowerShell or Command Prompt), use `;` instead of `:` in the classpath: `java -cp "out;lib/gson-2.11.0.jar" Main`. Run everything from the repo root, because the program reads `data/` by relative path. No API key is needed.

## Usage

```
java -cp out:lib/gson-2.11.0.jar Main [<deliveries.csv> <target> <stakesLevel> [rivalry]]
```

With no arguments it replays Kohli vs Pakistan (2022): target 160, stakes level 4. Example output (shortened):

```
No arguments: replaying Kohli vs Pakistan, 2022 (target 160, stakes level 4).
0.1   Rahul       2.01
9.1   Kohli       5.65
18.5  Kohli       8.01
19.1  Karthik     8.26
19.6  Ashwin      4.81
19.6  Ashwin      2.00
Used the default strike rate for: Rahul, Rohit, Suryakumar, Axar, Hardik, Karthik, Ashwin
```

With the rivalry flag, the same moments score higher (18.5 goes from 8.01 to 8.52):

```
java -cp out:lib/gson-2.11.0.jar Main data/match_kohli_pak_2022.csv 160 4 rivalry
```

Another match works if you supply a CSV with the columns `n,ball,striker,bat,extra,out`, where `extra` is blank or `wd`, `nb`, `b` or `lb` followed by runs (for example `wd1`, `b3`), and `out` is blank or `W`. Bad arguments, missing files and malformed rows print a clear message instead of crashing.

## Tests

```
for t in TestStakes TestBaselines TestBucket TestSituation TestScore TestLoader; do echo "== $t"; java -cp out:lib/gson-2.11.0.jar $t; done
```

## Roadmap

- [x] Repo, README and system diagram
- [x] Stakes table loaded from JSON
- [x] Per-batter career baselines with a default for unknown batters
- [x] Pressure bucket with decay
- [x] Situation multiplier
- [x] 2-to-9 score combining bucket, situation and stakes
- [x] Replay of a full chase from CSV, validated against Kohli vs Pakistan 2022
- [x] Command-line entry point with error handling
- [x] Schedule feature: rivalry flag for stakes (built on its own branch and merged)
- [ ] Fetch a batter's career strike rate from the API when it is missing
- [ ] Live match state from a web source, including who is on strike
- [ ] A score for bowlers
- [ ] Batting-first matches
- [ ] A website
- [ ] More validation matches (only one is tested so far)

## What Changed From the Plan

The original plan fetched live matches from the Cricket Data API. The free tier only returns team scores, with no batters, so the MVP became a replay engine. Baselines were looked up in the API once by hand and saved to a file, and the program makes no API calls when it runs.

## Limitations

- Only one match is validated, and the constants were tuned on it.
- Every batter except Kohli uses the default strike rate of 135, so their early-over scores are less personal.
- Only chases (batting second) are supported.
- The CSV needs the striker on every ball.

## Demo
Demo Video - https://www.youtube.com/watch?v=E_H124i1q2M


## Design Documents

- [Eisenhower Matrix](docs/Eisenhower%20Matrix.pdf)
- [System diagram](docs/System%20Diagram.png)
