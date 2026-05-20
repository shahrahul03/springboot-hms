package com.hms.service;

import com.hms.entity.Appointment;
import com.hms.entity.Patient;
import com.hms.entity.Prescription;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Service
public class PdfService {

    private static final Logger log = LoggerFactory.getLogger(PdfService.class);

    public ByteArrayInputStream generateAppointmentPdf(Appointment appointment) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("HMS - Appointment Details"));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Appointment ID: " + appointment.getId()));
            document.add(new Paragraph("Patient Name: " + appointment.getPatient().getName()));
            document.add(new Paragraph("Doctor Name: " + appointment.getDoctor().getName()));
            document.add(new Paragraph("Date: " + appointment.getDate()));
            document.add(new Paragraph("Time: " + appointment.getTime()));
            document.add(new Paragraph("Status: " + appointment.getStatus()));

            document.close();
        } catch (DocumentException ex) {
            log.error("Failed to generate appointment PDF for ID {}: {}", appointment.getId(), ex.getMessage());
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    public ByteArrayInputStream generatePatientReport(Patient patient, List<Appointment> appointments) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("HMS - Patient Report"));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Patient Name: " + patient.getName()));
            document.add(new Paragraph("Gender: " + patient.getGender()));
            document.add(new Paragraph("Contact: " + patient.getContact()));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Appointments History:"));

            for (Appointment app : appointments) {
                document.add(new Paragraph("- " + app.getDate() + " " + app.getTime() + " | Dr. " + app.getDoctor().getName() + " | Status: " + app.getStatus()));
            }

            document.close();
        } catch (DocumentException ex) {
            log.error("Failed to generate patient report PDF: {}", ex.getMessage());
        }

        return new ByteArrayInputStream(out.toByteArray());
    }

    public ByteArrayInputStream generatePrescriptionPdf(Prescription prescription) {
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            document.add(new Paragraph("HMS - Medical Prescription"));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Prescription ID: " + prescription.getId()));
            document.add(new Paragraph("Date: " + prescription.getDate()));
            document.add(new Paragraph("Patient Name: " + prescription.getPatient().getName()));
            document.add(new Paragraph("Doctor Name: " + prescription.getDoctor().getName()));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Prescribed Medications:"));
            document.add(new Paragraph("- Medicine: " + prescription.getMedicineName()));
            document.add(new Paragraph("- Dosage: " + prescription.getDosage()));
            document.add(new Paragraph("- Instructions: " + prescription.getInstructions()));

            document.close();
        } catch (DocumentException ex) {
            log.error("Failed to generate prescription PDF for ID {}: {}", prescription.getId(), ex.getMessage());
        }

        return new ByteArrayInputStream(out.toByteArray());
    }
}
