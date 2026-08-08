package com.carsales.carsales.service;

import com.carsales.carsales.dto.MonthlyCountDto;
import com.carsales.carsales.dto.UploadSalesResponse;
import com.carsales.carsales.dto.YearlyCountDto;
import com.carsales.carsales.entity.CarSales;
import com.carsales.carsales.repository.CarSalesRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class carSalesServiceImp implements CarSalesService {

    private final CarSalesRepository repository;

    public carSalesServiceImp(CarSalesRepository repository) {
        this.repository = repository;
    }


    @Override
    public UploadSalesResponse uploadCsv(MultipartFile file) {
        int totalRecords = 0;
        List<CarSales> cars = new ArrayList<>();

        int failcount = 0;


        try (BufferedReader bufferedReader
                     = new BufferedReader(new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {


            //csv format
            CSVFormat csvFormat = CSVFormat.DEFAULT.builder()
                    .setHeader() //header
                    .setSkipHeaderRecord(true) //skipped the header (it not be treated as data)
                    .setIgnoreHeaderCase(true)  //make is case in-sensitive
                    .setTrim(true) //removing the extra spaces
                    .build();// build our csv


            CSVParser csvParser = CSVParser.parse(bufferedReader, csvFormat);
            for (CSVRecord record : csvParser) {
                totalRecords++;

                try {


                    String carNumber = record.get("Car Number");
                    boolean exists = repository.existsByCarNumber(carNumber);
                    if (exists) {
                        failcount++;
                        System.out.println("duplicate data found" + carNumber);
                        continue;
                    }
                    CarSales carSales = new CarSales();
                    carSales.setCarNumber(record.get("Car Number"));
                    carSales.setBrand(record.get("Brand"));
                    carSales.setModel(record.get("Model"));
                    carSales.setColor(record.get("Color"));
                    carSales.setYear(Integer.parseInt(record.get("Year")));
                    carSales.setDateOfPurchaes(LocalDate.parse(record.get("Date of Purchase"), DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                    carSales.setTimeOfPurchaes(LocalTime.parse(record.get("Time of Purchase")));
                    carSales.setPrice(Long.parseLong(record.get("Price (Rs)")));
                    carSales.setMilage(Double.parseDouble(record.get("Mileage (km/l)")));
                    carSales.setEngine(Integer.parseInt(record.get("Engine (cc)")));
                    carSales.setFuleType(record.get("Fuel Type"));
                    carSales.setPaymentMode(record.get("Payment Mode"));
                    carSales.setState(record.get("State"));
                    carSales.setCity(record.get("City"));
                    carSales.setCustomerName(record.get("Customer Name"));
                    carSales.setContactNumber(record.get("Contact Number"));
                    carSales.setEmail(record.get("Email"));
                    carSales.setWarrantyPeriod(Integer.parseInt(record.get("Warranty Period (years)")));

                    cars.add(carSales);
                } catch (Exception e) {
                    failcount++;

                    System.out.println("----------------------------");
                    System.out.println("Row : " + record.getRecordNumber());
                    System.out.println(record);
                    e.printStackTrace();
                }

            }
            if (!cars.isEmpty()) {
                repository.saveAll(cars);
            }
        } catch (Exception exception) {
            throw new RuntimeException("Unable to parse CSV " + exception.getMessage());

        }

        int succesCount = totalRecords - failcount;
        return new UploadSalesResponse(totalRecords, succesCount, failcount);
    }

    @Override
    public List<YearlyCountDto> getYearlyCarsCount() {
        return repository.getYearlyCount();
    }

    @Override
    public List<MonthlyCountDto> getMonthlyCountByYear(int year) {
        List<MonthlyCountDto> data = repository.getMonthlyCountByYear(year);

        Map<Integer, Long> map = data.stream()
                .collect(Collectors.toMap(
                        MonthlyCountDto::month,
                        MonthlyCountDto::count
                ));

        List<MonthlyCountDto> result = new ArrayList<>();

        for (int i = 1; i <= 12; i++) {
            result.add(new MonthlyCountDto(
                    i,
                    map.getOrDefault(i, 0L)
            ));
        }

        return result;
    }
}
