package com.ams.easygo.booking.service;

import java.sql.SQLException;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import com.ams.easygo.booking.bean.Booking;
import com.ams.easygo.booking.dao.BookingDao;
import com.ams.easygo.login.bean.Customer;
import com.ams.easygo.util.PasswordUtil;

public class BookingService {

	public List<Booking> getUpcomingBooking(long userid) {
		BookingDao dao = new BookingDao();
		return dao.getUpcomingBooking(userid);
	}

	public boolean insertBooking(Booking b) {
		BookingDao dao = new BookingDao();
		try {
			return dao.insertBooking(b);
		} catch (SQLException e) {
			System.out.println("Failed to book ticket!" + e);
		}
		return false;

	}
	@Autowired
	PasswordUtil pwPasswordUtil;
	public boolean updateUser(int userId, String Password,String CustomerCategory,long Phone,String EmailId,String Address1,String Address2,String City,String State,String Country,long ZipCode,Date date) {
		Customer customer = new Customer();
        //customer.setUserName(UserName);
        customer.setPassword(pwPasswordUtil.hashPassword(Password));
        customer.setPhone(Phone);
        customer.setEmailId(EmailId);
        customer.setAddress1(Address1);
        customer.setAddress2(Address2);
        customer.setCity(City);
        customer.setState(State);
        customer.setUserCategory(CustomerCategory);
        customer.setCountry(Country);     
        customer.setZipCode(ZipCode);
        Date dateStr =date;
        customer.setDob(dateStr);
        customer.setRole("Customer");
        customer.setLogined(true);
        
		BookingDao dao = new BookingDao();
		return dao.updateCustomer(userId, customer);
	}

	public boolean deleteCustomer(int customerId) {
		BookingDao dao = new BookingDao();
		return dao.deleteCustomer(customerId);
	}

	public List<Booking> getCompletedBooking(long userid) {
		BookingDao dao = new BookingDao();
		return dao.getCompletedBooking(userid);
	}

	public List<Booking> getCancelledBooking(long userid) {
		BookingDao dao = new BookingDao();
		return dao.getCancelledBooking(userid);
	}

	public double cancelBooking(int bid) {
		BookingDao dao = new BookingDao();
		return dao.cancelBooking(bid);
	}
	
	public int getUserId(String uname) {
		BookingDao dao = new BookingDao();
		return dao.getUserId(uname);
	}


}