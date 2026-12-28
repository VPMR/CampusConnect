# CampusConnect 5-minute user test

This is a script to run with real students. **No sessions have been run yet**, so the notes table is blank.

## Before each student

1. Use a local copy with the demo data, on a phone-sized screen. See the setup note at the end.
2. Restart the app so everyone starts with the same events and seats.
3. Open the homepage.

Do not help, explain or react to choices. If a student asks what to do, say: "What would you do if I weren't here?" If they are stuck when the time runs out, move on and note it.

## Intro (30 seconds)

> Hi, thanks for helping. I'm looking at a website for college events. I'm testing the website, not you, so there are no wrong answers.
>
> I'll give you three short things to do. Please say what you're thinking as you go. I may not answer questions until the end.
>
> Please use a made-up name, roll number and email. I'll take notes without your name. You can stop at any time. Is that okay?

## Tasks (3 minutes)

Read each task aloud, exactly as written.

| Task | Read aloud | Time | Watch for (do not read aloud) |
|---|---|---|---|
| 1 | "Find something you'd like to go to. Tell me what you'd need to know to plan your day around it." | 1 min | How they look through the events. What they look for and whether they find it. |
| 2 | "Sign up for it." | 1 min | Where they pause or scroll. Whether they check the event before submitting. What they do on the last page. |
| 3 | "It's now a few days later, and you can't go any more. Show me what you'd do." | 1 min | Where they go first. Whether they reach an outcome. |

**Before task 3:** close the tab and open the homepage in a new one. If the student saved their ticket in task 2, let them use it, and note how they saved it.

## Questions (1.5 minutes)

Ask these as written. To follow up, say only "Tell me more about that."

1. How did you choose that event?
2. What did you expect to happen after you signed up?
3. How did the last task go for you?
4. What, if anything, would you change?

## Notes

Write what the student did and said, not what you think it means. For each task, record **done**, **done with difficulty** or **not done**.

| | Task 1 | Task 2 | Task 3 | Q1 | Q2 | Q3 | Q4 | Other notes |
|---|---|---|---|---|---|---|---|---|
| Student 1 | | | | | | | | |
| Student 2 | | | | | | | | |
| Student 3 | | | | | | | | |
| Student 4 | | | | | | | | |
| Student 5 | | | | | | | | |

## Setup note

Run these from the repo folder, with Docker running:

```sh
docker build -t campus .
docker run -d --name campus-demo -p 8080:8080 campus
```

Open <http://localhost:8080> in a browser window set to 500 px wide. Before each new student, run `docker restart campus-demo` to reset the events and seats.
