package io.github.createdelight.tetrainsight.client;

public interface HoloSortPaginationAccess {
   int tetraInsight$currentPage();

   int tetraInsight$totalPages();

   int tetraInsight$visibleItemCount();

   int tetraInsight$filteredItemCount();

   void tetraInsight$setPage(int var1);

   void tetraInsight$setQuery(String var1);
}
