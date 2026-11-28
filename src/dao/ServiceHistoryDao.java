// File: dao/ServiceHistoryDao.java
package dao;

import model.ServiceHistory;
import java.util.List;

public interface ServiceHistoryDao {

    List<ServiceHistory> findAll();
}