# BDS0702 Modernization

## COBOL → Java Mapping (AWS context)

| COBOL Paragraph / Data Item | Java Representation | Notes |
|-----------------------------|---------------------|-------|
| `EMPFILE` (fixed‑length 43) | Read raw bytes, slice per `RECORD_LENGTH = 43` |
| `EMPSURNAME` PIC X(15) | `String surname = record.substring(9, 24);` |
| `EMPFORENAME` PIC X(10) | `String forename = record.substring(24, 34);` |
| `EMPYOB` PIC 9(4) | `String yob = record.substring(34, 38);` |
| `EMPMOB` PIC 99 | `String mob = record.substring(38, 40);` |
| `EMPDOB` PIC 99 | `String dob = record.substring(40, 42);` |
| Display logic | `System.out.println(forename + " " + surname + " - " + mob + "/" + dob + "/" + yob);` |
| Environment file path | `System.getenv("EMPFILE_PATH")` |

The Java program runs in a Docker container (see `Dockerfile`). When deployed on AWS (e.g., ECS/Fargate), set the `EMPFILE_PATH` environment variable to the S3‑mounted location of the employee file.
