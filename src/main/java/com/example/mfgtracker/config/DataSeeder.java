package com.example.mfgtracker.config;

import com.example.mfgtracker.domain.*;
import com.example.mfgtracker.repository.*;
import com.example.mfgtracker.service.OrderService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@Profile("!noseed & !test")
public class DataSeeder implements CommandLineRunner {
    private final ProcessStepRepository stepRepo;
    private final ResourceRepository resourceRepo;
    private final StepResourceRequirementRepository reqRepo;
    private final OrderService orderService;

    public DataSeeder(ProcessStepRepository stepRepo, ResourceRepository resourceRepo,
                      StepResourceRequirementRepository reqRepo, OrderService orderService) {
        this.stepRepo = stepRepo;
        this.resourceRepo = resourceRepo;
        this.reqRepo = reqRepo;
        this.orderService = orderService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (stepRepo.count() > 0) return;

        var cut   = stepRepo.save(new ProcessStep("CUT",   "Cutting",      1, 3));
        var weld  = stepRepo.save(new ProcessStep("WELD",  "Welding",      2, 2));
        var paint = stepRepo.save(new ProcessStep("PAINT", "Painting",     3, 2));
        var qc    = stepRepo.save(new ProcessStep("QC",    "QC & Packing", 4, null));

        var steel  = resourceRepo.save(new Resource("STEEL", "Steel tube",      ResourceType.MATERIAL,     "kg",         bd(500)));
        var paintR = resourceRepo.save(new Resource("PAINT", "Powder paint",    ResourceType.MATERIAL,     "kg",         bd(80)));
        var box    = resourceRepo.save(new Resource("BOX",   "Carton box",      ResourceType.MATERIAL,     "pcs",        bd(200)));
        var cnc    = resourceRepo.save(new Resource("CNC",   "CNC cutter",      ResourceType.MACHINE_TIME, "machine-hr", bd(40)));
        var welder = resourceRepo.save(new Resource("WELDM", "Welding station", ResourceType.MACHINE_TIME, "machine-hr", bd(60)));
        var labour = resourceRepo.save(new Resource("LAB",   "Operator",        ResourceType.LABOUR,       "man-hr",     bd(300)));

        req(cut,   steel,  "3.0");  req(cut,   cnc,    "0.2");  req(cut,   labour, "0.3");
        req(weld,  welder, "0.5");  req(weld,  labour, "0.6");
        req(paint, paintR, "0.4");  req(paint, labour, "0.2");
        req(qc,    box,    "1");    req(qc,    labour, "0.1");

        var o1 = orderService.create("Steel chair - Model A", 10);
        var o2 = orderService.create("Steel chair - Model B", 5);
        var o3 = orderService.create("Bar stool", 8);
        orderService.create("Steel table", 4);

        orderService.advance(o1.getId()); orderService.advance(o1.getId()); orderService.advance(o1.getId());
        orderService.advance(o2.getId()); orderService.advance(o2.getId());
        orderService.advance(o3.getId());
    }

    private void req(ProcessStep s, Resource r, String perUnit) {
        reqRepo.save(new StepResourceRequirement(s, r, new BigDecimal(perUnit)));
    }

    private static BigDecimal bd(int v) { return BigDecimal.valueOf(v); }
}
