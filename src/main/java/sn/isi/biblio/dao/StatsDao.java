package sn.isi.biblio.dao;

import java.util.Map;

public interface StatsDao {

    Map<String, Integer> findTopBorrowedBooks(int limit);

    Map<String, Integer> findLoanCountByCategory();

    Map<String, Integer> findTopActiveStudents(int limit);

    double findOccupancyRate();
}
