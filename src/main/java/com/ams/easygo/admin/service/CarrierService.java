package com.ams.easygo.admin.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ams.easygo.admin.bean.Carrier;
import com.ams.easygo.admin.dao.CarrierDao;

@Service
public class CarrierService {
	@Autowired
	private CarrierDao dao;

	public List<Carrier> getCarrierList() {
		return dao.getCarrierList();
	}

	public Carrier getCarrierDetails(int carrierId) {
		return dao.getCarrierDetails(carrierId);
	}

	public boolean insertCarrier(Carrier c) {
		return dao.insertCarrier(c);

	}

	public boolean deleteCarrier(int carrierId) throws SQLException {
		return dao.deleteCarrier(carrierId);
	}

	public boolean updateCarrier(int carrierId, Carrier carrier) {
		return dao.updateCarrier(carrierId, carrier);
	}

}