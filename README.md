## LGAS Level Generator Manual

### Setup + Running the Level Generator

In order to run our LevelGenerator all you have to do is run the `LGASGenerateLevel.java` file under the `root/levelGenerators/LGAS` folder. Our model has been plugged in so that upon pressing play it will use our generator.

It specifically can be found on line 27: `MarioLevelGenerator generator = new levelGenerators.LGAS.LevelGenerator();`

Upon running the file, it will begin to have Mario run through our 20 generated levels that can be found in `levels\LGAS'.

### Reproducing Experiments

We also created `TestEvalScript.java` which the data of running 100 different generated levels. You can run this file to run through 100 different generated levels and will print out completion rate, average jumps per level, and the average enemy density. This file also will save this data in `eval_log.txt` which can be found under `root/results`.

**This script makes the level genreation start at a specific seed so that it runs the same 100 levels every time for consistent data tracking.**

