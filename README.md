# Astrarium
An "Astrarium" puzzle minigame generator.

This is a puzzle generator for Astrarium minigames, which were presented in Dragon Age: Inquisition. I first coded it in R language, which is a language mainly focused on Statistics and Science. So I created this Java version with some good help from Microsoft Copilot.

Here is my post about the R version:
https://rfunctions.blogspot.com/2021/05/astrarium2-r-game-about-linking-stars.html

As I wrote in the post, the constellations shown here are examples of Eulerian paths. Eulerian paths are paths in graphs that do not repeat the same edges. There are two types of Eulerian paths: (type 1) those having two vertices (stars) connected by an odd number of edges (connections or links), and (type 2) those that only have vertices (stars) connected by an even number of links. This second type of path is called Eulerian circuit (subtype of Eulerian path). Type 1 paths always start on one of the two vertices (stars) with an odd number of vertices, whereas type 2 paths start at any vertex (star). In this updated version I do not use Eulerian circuits.

R Version:

<img width="394" height="136" alt="image" src="https://github.com/user-attachments/assets/9b753814-7446-426b-b2b0-fca22506f121" />


This version (Java):
<img width="1172" height="783" alt="image" src="https://github.com/user-attachments/assets/1296fe5e-7a13-4126-ad5e-b78acd870b4b" />

---

# Functionalities:
- Story Mode
- Arcade Mode
- Some options
- Score persistency
- Achievements
- Animated UI

---

# Technologies used:

- **Java** (Please, install Java on your computer before running the game)
- Coded in VSCode

---

# TUTORIAL:

Install latest Java version and run the jar file.

# For devs:
You can also use the java code provided here and paste it to VsCode.

---

# NOTA PARA USUÁRIOS DE VSCODE:

- Não esqueça de instalar as extensões para poder trabalhar em Java:

<img width="917" height="488" alt="image" src="https://github.com/user-attachments/assets/00710e2a-ea99-445a-8403-1a074f725ba3" />
