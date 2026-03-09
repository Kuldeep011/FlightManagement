package com.ams.easygo.admin.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ams.easygo.admin.bean.Carrier;
import com.ams.easygo.admin.service.CarrierService;
import com.google.gson.Gson;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/carrier")
public class CarrierController {

    @Autowired
    private CarrierService service;

    @Lazy
    public CarrierController(CarrierService service) {
        this.service = service;
    }

    @GetMapping("/")
    public String hello() {
        return "Carrier Service is running...";
    }

    @GetMapping("/list")
    public String getCarrierList() {
        System.out.println("Fetching Carrier List...");
        List<Carrier> carrierList = service.getCarrierList();
        String response = new Gson().toJson(carrierList);
        System.out.println(response);
        return response;
    }

    @GetMapping("/search/{carrierId}")
    public String getCarrierDetails(@PathVariable int carrierId) {
        System.out.println("Fetching Carrier Details for ID: " + carrierId);
        Carrier carrier = service.getCarrierDetails(carrierId);
        if (carrier == null) {
            return new Gson().toJson("Carrier not found");
        }
        String response = new Gson().toJson(carrier);
        System.out.println(response);
        return response;
    }

    @PostMapping("/insert")
    public String insertCarrier(@RequestBody Carrier carrier) {
        System.out.println("Inserting Carrier Details: " + new Gson().toJson(carrier));
        boolean success = service.insertCarrier(carrier);
        String result = success ? "Carrier registered successfully" : "Carrier registration failed";
        String response = new Gson().toJson(result);
        System.out.println(response);
        return response;
    }

    @DeleteMapping("/delete/{carrierId}")
    public String deleteCarrier(@PathVariable int carrierId) throws SQLException {
        System.out.println("Deleting Carrier with ID: " + carrierId);
        boolean success = service.deleteCarrier(carrierId);
        String result = success ? "Carrier deleted successfully" : "Carrier deletion failed";
        String response = new Gson().toJson(result);
        System.out.println(response);
        return response;
    }

    @PutMapping("/update/{carrierId}")
    public String updateCarrier(@PathVariable int carrierId, @RequestBody Carrier carrier) {
        System.out.println("Updating Carrier Details for ID: " + carrierId + " -> " + new Gson().toJson(carrier));
        boolean success = service.updateCarrier(carrierId, carrier);
        String result = success ? "Carrier updated successfully" : "Carrier update failed";
        String response = new Gson().toJson(result);
        System.out.println(response);
        return response;
    }
}
