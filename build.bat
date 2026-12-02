@echo off
if not exist out mkdir out
javac -d out -sourcepath src src\Main.java