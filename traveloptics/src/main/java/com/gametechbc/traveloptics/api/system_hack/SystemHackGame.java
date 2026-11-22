package com.gametechbc.traveloptics.api.system_hack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public class SystemHackGame {
   private static final int GENERATION_ATTEMPTS = 128;
   private static final int MIN_MODIFIERS = 2;
   private static final int MODIFIER_DENSITY_DIVISOR = 12;
   private static final float CORRUPTION_TIME_PENALTY = 0.1F;
   private final SystemHackLevel level;
   private final String[][] matrix;
   private final boolean[][] used;
   private final SystemHackGame.CellModifier[][] modifiers;
   private final List<SystemHackLevel.Sequence> displaySequences;
   private final int[] displayToOriginal;
   private final boolean[] solved;
   private final int[] progress;
   private final int[] anchors;
   private final int[] solvedAt;
   private final List<String> buffer = new ArrayList<>();
   private final List<SystemHackGame.Cell> pickedPath = new ArrayList<>();
   private SystemHackGame.Axis axis = SystemHackGame.Axis.ROW;
   private int lockedIndex = 0;
   private SystemHackGame.State state = SystemHackGame.State.READY;
   private long deadline;
   private long remainingMillis;

   public SystemHackGame(SystemHackLevel level) {
      this.level = level;
      this.matrix = new String[level.gridSize()][level.gridSize()];
      this.used = new boolean[level.gridSize()][level.gridSize()];
      this.modifiers = new SystemHackGame.CellModifier[level.gridSize()][level.gridSize()];
      this.remainingMillis = (long)level.timeSeconds() * 1000L;

      for (int row = 0; row < level.gridSize(); row++) {
         for (int column = 0; column < level.gridSize(); column++) {
            this.modifiers[row][column] = SystemHackGame.CellModifier.NONE;
         }
      }

      RandomSource random = RandomSource.create();
      int count = level.sequences().size();
      this.solved = new boolean[count];
      this.progress = new int[count];
      this.anchors = new int[count];
      this.solvedAt = new int[count];
      this.displayToOriginal = new int[count];
      List<Integer> order = new ArrayList<>();

      for (int i = 0; i < count; i++) {
         order.add(i);
      }

      for (int i = order.size() - 1; i > 0; i--) {
         Collections.swap(order, i, random.nextInt(i + 1));
      }

      List<SystemHackLevel.Sequence> display = new ArrayList<>();

      for (int i = 0; i < count; i++) {
         this.displayToOriginal[i] = order.get(i);
         display.add(level.sequences().get(order.get(i)));
         this.solvedAt[i] = -1;
      }

      this.displaySequences = List.copyOf(display);
      this.generate(random);
   }

   private void generate(RandomSource random) {
      List<String> required = new ArrayList<>();

      for (SystemHackLevel.Sequence sequence : this.level.sequences()) {
         required.addAll(sequence.codes());
      }

      int size = this.level.gridSize();
      int slack = Math.max(1, this.level.bufferSize() - required.size() + 1);

      for (int attempt = 0; attempt < 128; attempt++) {
         List<SystemHackGame.Cell> path = this.buildPath(random, size, this.level.bufferSize());
         if (path != null) {
            String[][] grid = new String[size][size];
            int offset = random.nextInt(slack);

            for (int step = 0; step < path.size(); step++) {
               SystemHackGame.Cell cell = path.get(step);
               int requiredIndex = step - offset;
               if (requiredIndex >= 0 && requiredIndex < required.size()) {
                  grid[cell.row()][cell.column()] = required.get(requiredIndex);
               } else {
                  grid[cell.row()][cell.column()] = this.randomCode(random);
               }
            }

            this.fillRemaining(grid, random);
            this.copyGrid(grid);
            this.placeModifiers(random, path);
            return;
         }
      }

      String[][] fallback = new String[size][size];
      this.fillRemaining(fallback, random);
      this.copyGrid(fallback);
      this.placeModifiers(random, List.of());
   }

   private List<SystemHackGame.Cell> buildPath(RandomSource random, int size, int length) {
      boolean[][] taken = new boolean[size][size];
      List<SystemHackGame.Cell> path = new ArrayList<>();
      SystemHackGame.Axis pathAxis = SystemHackGame.Axis.ROW;
      int index = 0;

      for (int step = 0; step < length; step++) {
         List<SystemHackGame.Cell> candidates = new ArrayList<>();

         for (int i = 0; i < size; i++) {
            int row = pathAxis == SystemHackGame.Axis.ROW ? index : i;
            int column = pathAxis == SystemHackGame.Axis.ROW ? i : index;
            if (!taken[row][column]) {
               candidates.add(new SystemHackGame.Cell(row, column));
            }
         }

         if (candidates.isEmpty()) {
            return null;
         }

         SystemHackGame.Cell picked = candidates.get(random.nextInt(candidates.size()));
         path.add(picked);
         taken[picked.row()][picked.column()] = true;
         if (pathAxis == SystemHackGame.Axis.ROW) {
            pathAxis = SystemHackGame.Axis.COLUMN;
            index = picked.column();
         } else {
            pathAxis = SystemHackGame.Axis.ROW;
            index = picked.row();
         }
      }

      return path;
   }

   private void placeModifiers(RandomSource random, List<SystemHackGame.Cell> solutionPath) {
      int size = this.level.gridSize();
      int amount = Math.max(2, size * size / 12);
      Set<Integer> pathKeys = new HashSet<>();

      for (SystemHackGame.Cell cell : solutionPath) {
         pathKeys.add(cell.row() * size + cell.column());
      }

      List<String> fillers = this.level.fillerCodes();
      List<SystemHackGame.Cell> proxyCandidates = new ArrayList<>();
      List<SystemHackGame.Cell> proxyFallback = new ArrayList<>();
      List<SystemHackGame.Cell> corruptCandidates = new ArrayList<>();

      for (int row = 0; row < size; row++) {
         for (int column = 0; column < size; column++) {
            SystemHackGame.Cell cell = new SystemHackGame.Cell(row, column);
            corruptCandidates.add(cell);
            if (!pathKeys.contains(row * size + column)) {
               if (this.level.isFillerCode(this.matrix[row][column])) {
                  proxyCandidates.add(cell);
               } else {
                  proxyFallback.add(cell);
               }
            }
         }
      }

      shuffleCells(proxyCandidates, random);
      shuffleCells(proxyFallback, random);
      shuffleCells(corruptCandidates, random);
      int placedProxies = 0;

      for (SystemHackGame.Cell cell : proxyCandidates) {
         if (placedProxies >= amount) {
            break;
         }

         this.modifiers[cell.row()][cell.column()] = SystemHackGame.CellModifier.PROXY;
         placedProxies++;
      }

      if (placedProxies < amount && !fillers.isEmpty()) {
         for (SystemHackGame.Cell cell : proxyFallback) {
            if (placedProxies >= amount) {
               break;
            }

            this.matrix[cell.row()][cell.column()] = fillers.get(random.nextInt(fillers.size()));
            this.modifiers[cell.row()][cell.column()] = SystemHackGame.CellModifier.PROXY;
            placedProxies++;
         }
      }

      int placedCorrupted = 0;

      for (SystemHackGame.Cell cell : corruptCandidates) {
         if (placedCorrupted >= amount) {
            break;
         }

         if (this.modifiers[cell.row()][cell.column()] == SystemHackGame.CellModifier.NONE) {
            this.modifiers[cell.row()][cell.column()] = SystemHackGame.CellModifier.CORRUPTED;
            placedCorrupted++;
         }
      }
   }

   private static void shuffleCells(List<SystemHackGame.Cell> cells, RandomSource random) {
      for (int i = cells.size() - 1; i > 0; i--) {
         Collections.swap(cells, i, random.nextInt(i + 1));
      }
   }

   private void fillRemaining(String[][] grid, RandomSource random) {
      for (int row = 0; row < grid.length; row++) {
         for (int column = 0; column < grid.length; column++) {
            if (grid[row][column] == null) {
               grid[row][column] = this.randomCode(random);
            }
         }
      }
   }

   private void copyGrid(String[][] grid) {
      for (int row = 0; row < grid.length; row++) {
         System.arraycopy(grid[row], 0, this.matrix[row], 0, grid.length);
      }
   }

   private String randomCode(RandomSource random) {
      List<String> pool = this.level.codePool();
      return pool.get(random.nextInt(pool.size()));
   }

   public boolean isSelectable(int row, int column) {
      if (this.state != SystemHackGame.State.READY && this.state != SystemHackGame.State.RUNNING) {
         return false;
      } else if (row >= 0 && column >= 0 && row < this.level.gridSize() && column < this.level.gridSize()) {
         if (this.used[row][column]) {
            return false;
         } else {
            return this.axis == SystemHackGame.Axis.ROW ? row == this.lockedIndex : column == this.lockedIndex;
         }
      } else {
         return false;
      }
   }

   public boolean select(int row, int column) {
      if (!this.isSelectable(row, column)) {
         return false;
      } else {
         if (this.state == SystemHackGame.State.READY) {
            this.state = SystemHackGame.State.RUNNING;
            this.deadline = System.currentTimeMillis() + (long)this.level.timeSeconds() * 1000L;
         }

         SystemHackGame.CellModifier modifier = this.modifiers[row][column];
         this.used[row][column] = true;
         this.pickedPath.add(new SystemHackGame.Cell(row, column));
         if (modifier != SystemHackGame.CellModifier.PROXY) {
            this.buffer.add(this.matrix[row][column]);
         }

         if (modifier == SystemHackGame.CellModifier.CORRUPTED) {
            this.applyCorruptionPenalty();
         }

         if (this.axis == SystemHackGame.Axis.ROW) {
            this.axis = SystemHackGame.Axis.COLUMN;
            this.lockedIndex = column;
         } else {
            this.axis = SystemHackGame.Axis.ROW;
            this.lockedIndex = row;
         }

         this.evaluate();
         if (this.state == SystemHackGame.State.RUNNING && this.remainingMillis <= 0L) {
            this.state = SystemHackGame.State.FAILED;
         }

         return true;
      }
   }

   private void applyCorruptionPenalty() {
      long penalty = (long)((float)((long)this.level.timeSeconds() * 1000L) * 0.1F);
      this.deadline -= penalty;
      this.remainingMillis = Math.max(0L, this.deadline - System.currentTimeMillis());
   }

   private void evaluate() {
      for (int i = 0; i < this.solved.length; i++) {
         List<String> codes = this.displaySequences.get(i).codes();
         if (!this.solved[i]) {
            int matchStart = this.findSequence(codes);
            if (matchStart >= 0) {
               this.solved[i] = true;
               this.solvedAt[i] = matchStart;
            }
         }

         if (this.solved[i]) {
            this.progress[i] = codes.size();
            this.anchors[i] = this.solvedAt[i];
         } else {
            this.progress[i] = this.matchedPrefix(codes);
            this.anchors[i] = this.buffer.size() - this.progress[i];
         }
      }

      if (this.allSolved()) {
         this.state = SystemHackGame.State.SOLVED;
      } else if (this.buffer.size() >= this.level.bufferSize() || !this.hasAvailableMove() || !this.isStillSolvable()) {
         this.state = SystemHackGame.State.FAILED;
      }
   }

   private int findSequence(List<String> codes) {
      if (codes.size() > this.buffer.size()) {
         return -1;
      } else {
         for (int start = 0; start + codes.size() <= this.buffer.size(); start++) {
            boolean match = true;

            for (int offset = 0; offset < codes.size(); offset++) {
               if (!this.buffer.get(start + offset).equals(codes.get(offset))) {
                  match = false;
                  break;
               }
            }

            if (match) {
               return start;
            }
         }

         return -1;
      }
   }

   private int matchedPrefix(List<String> codes) {
      int max = Math.min(codes.size() - 1, this.buffer.size());

      for (int length = max; length > 0; length--) {
         boolean match = true;

         for (int offset = 0; offset < length; offset++) {
            if (!this.buffer.get(this.buffer.size() - length + offset).equals(codes.get(offset))) {
               match = false;
               break;
            }
         }

         if (match) {
            return length;
         }
      }

      return 0;
   }

   private boolean isStillSolvable() {
      int freeSlots = this.level.bufferSize() - this.buffer.size();

      for (int i = 0; i < this.solved.length; i++) {
         if (!this.solved[i]) {
            int needed = this.displaySequences.get(i).length() - this.progress[i];
            if (needed > freeSlots) {
               return false;
            }
         }
      }

      return true;
   }

   private boolean hasAvailableMove() {
      for (int i = 0; i < this.level.gridSize(); i++) {
         int row = this.axis == SystemHackGame.Axis.ROW ? this.lockedIndex : i;
         int column = this.axis == SystemHackGame.Axis.ROW ? i : this.lockedIndex;
         if (!this.used[row][column]) {
            return true;
         }
      }

      return false;
   }

   public boolean allSolved() {
      for (boolean value : this.solved) {
         if (!value) {
            return false;
         }
      }

      return true;
   }

   public void update() {
      if (this.state == SystemHackGame.State.RUNNING) {
         this.remainingMillis = Math.max(0L, this.deadline - System.currentTimeMillis());
         if (this.remainingMillis <= 0L) {
            this.state = SystemHackGame.State.FAILED;
         }
      }
   }

   public float getRemainingSeconds() {
      return (float)this.remainingMillis / 1000.0F;
   }

   public float getTimeFraction() {
      float total = (float)this.level.timeSeconds();
      return total <= 0.0F ? 1.0F : Mth.clamp(this.getRemainingSeconds() / total, 0.0F, 1.0F);
   }

   public List<SystemHackLevel.Sequence> getSequences() {
      return this.displaySequences;
   }

   public boolean isSequenceSolved(int displayIndex) {
      return this.solved[displayIndex];
   }

   public int getSequenceProgress(int displayIndex) {
      return this.progress[displayIndex];
   }

   public int getSequenceAnchor(int displayIndex) {
      return this.anchors[displayIndex];
   }

   public boolean sequenceContainsCode(int displayIndex, String code) {
      return displayIndex >= 0 && displayIndex < this.displaySequences.size() ? this.displaySequences.get(displayIndex).codes().contains(code) : false;
   }

   public String getDecodedText() {
      StringBuilder builder = new StringBuilder();

      for (int original = 0; original < this.level.sequences().size(); original++) {
         SystemHackLevel.Sequence sequence = this.level.sequences().get(original);
         boolean revealed = this.solved[this.displayIndexOf(original)];

         for (String code : sequence.codes()) {
            builder.append(revealed ? code : "-".repeat(code.length()));
         }
      }

      return builder.toString();
   }

   private int displayIndexOf(int originalIndex) {
      for (int i = 0; i < this.displayToOriginal.length; i++) {
         if (this.displayToOriginal[i] == originalIndex) {
            return i;
         }
      }

      return 0;
   }

   public SystemHackLevel getLevel() {
      return this.level;
   }

   public SystemHackGame.State getState() {
      return this.state;
   }

   public SystemHackGame.Axis getAxis() {
      return this.axis;
   }

   public int getLockedIndex() {
      return this.lockedIndex;
   }

   public String getCode(int row, int column) {
      return this.matrix[row][column];
   }

   public boolean isUsed(int row, int column) {
      return this.used[row][column];
   }

   public SystemHackGame.CellModifier getModifier(int row, int column) {
      return this.modifiers[row][column];
   }

   public List<String> getBuffer() {
      return this.buffer;
   }

   public List<SystemHackGame.Cell> getPickedPath() {
      return this.pickedPath;
   }

   public static enum Axis {
      ROW,
      COLUMN;
   }

   public static record Cell(int row, int column) {
   }

   public static enum CellModifier {
      NONE,
      CORRUPTED,
      PROXY;
   }

   public static enum State {
      READY,
      RUNNING,
      SOLVED,
      FAILED;
   }
}
