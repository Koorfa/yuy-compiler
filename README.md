# Yuy Compiler

A compiler for the **Yuy** language targeting JVM bytecode via Jasmin.

## Requirements

- JDK 11+
- `tools/jasmin.jar` (included in the repo)

## Clone

```bash
git clone <repo-url>
cd yuy-compiler
```

## Build

**Linux / macOS:**
```bash
./build.sh
```

**Windows:**
```cmd
.\build.bat
```

## Usage

**Linux / macOS:**
```bash
./yuy tests/testN.yuy
./yuy --jasmin tests/testN.yuy output/YuyProgram.j
./yuy --compile tests/testN.yuy output
./yuy --run tests/testN.yuy ROUTINE_NAME
```

**Windows:**
```cmd
.\yuy tests\testN.yuy
.\yuy --jasmin tests\testN.yuy output\YuyProgram.j
.\yuy --compile tests\testN.yuy output
.\yuy --run tests\testN.yuy ROUTINE_NAME
```

## Working with Jasmin output

To manually assemble an edited `.j` file:

**Linux / macOS:**
```bash
java -jar tools/jasmin.jar output/YuyProgram.j
java -cp output YuyProgram
```

**Windows:**
```cmd
java -jar tools\jasmin.jar output\YuyProgram.j
java -cp output YuyEntryPoint ROUTINE_NAME
```

## Project structure

```
yuy-compiler/
├── src/              # Compiler sources
├── tools/jasmin.jar  # Jasmin assembler
├── tests/            # .yuy test programs
├── build.sh          # Build script (Unix)
├── build.bat         # Build script (Windows)
├── yuy               # Runner script (Unix)
└── yuy.bat           # Runner script (Windows)
```