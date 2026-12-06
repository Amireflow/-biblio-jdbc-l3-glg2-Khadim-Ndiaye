package sn.isi.biblio.service;

import sn.isi.biblio.dao.StatsDao;
import sn.isi.biblio.dao.StatsDaoImpl;

import java.util.Map;

public class StatsService {

    private final StatsDao statsDao;

    public StatsService() {
        this.statsDao = new StatsDaoImpl();
    }

    public StatsService(StatsDao statsDao) {
        this.statsDao = statsDao;
    }

    public Map<String, Integer> getTop5BorrowedBooks() {
        return statsDao.findTopBorrowedBooks(5);
    }

    public Map<String, Integer> getLoansByCategory() {
        return statsDao.findLoanCountByCategory();
    }

    public Map<String, Integer> getTop5ActiveStudents() {
        return statsDao.findTopActiveStudents(5);
    }

    public double getOccupancyRate() {
        return statsDao.findOccupancyRate();
    }
}
