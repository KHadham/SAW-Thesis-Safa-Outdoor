package com.produk.saw.algorithm;

import com.produk.saw.dao.KriteriaDAO;
import com.produk.saw.dao.NilaiProdukDAO;
import com.produk.saw.dao.ProdukDAO;
import com.produk.saw.model.HasilSaw;
import com.produk.saw.model.Kriteria;
import com.produk.saw.model.NilaiProduk;
import com.produk.saw.model.Produk;

import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Class for calculating Simple Additive Weighting
 */
public class SAWCalculator {
    private static final Logger LOGGER = Logger.getLogger(SAWCalculator.class.getName());
    
    private final KriteriaDAO kriteriaDAO = new KriteriaDAO();
    private final ProdukDAO produkDAO = new ProdukDAO();
    private final NilaiProdukDAO nilaiProdukDAO = new NilaiProdukDAO();
    
    /**
     * Calculate SAW for all products
     * @param userId ID of the user performing the calculation
     * @return List of HasilSaw objects sorted by ranking
     */
    public List<HasilSaw> calculateSAW(int userId) {
        try {
            // Get all criteria and products
            List<Kriteria> kriteriaList = kriteriaDAO.getAllKriteria();
            List<Produk> produkList = produkDAO.getAllProduk();
            
            // Check if we have products and criteria
            if (produkList.isEmpty() || kriteriaList.isEmpty()) {
                LOGGER.log(Level.WARNING, "No products or criteria found");
                return Collections.emptyList();
            }
            
            // Get all nilai produk
            Map<String, Map<String, Integer>> nilaiProdukMap = getNilaiProdukMap();
            
            // Check if all products have values for all criteria
            if (!validateNilaiProduk(produkList, kriteriaList, nilaiProdukMap)) {
                LOGGER.log(Level.WARNING, "Not all products have values for all criteria");
                return Collections.emptyList();
            }
            
            // Calculate normalization values
            Map<String, Map<String, Double>> normalizedValues = normalizationMatrix(produkList, kriteriaList, nilaiProdukMap);
            
            // Calculate final values and rank products
            return calculateFinalValues(produkList, kriteriaList, normalizedValues, userId);
            
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error calculating SAW", ex);
        }
        
        return Collections.emptyList();
    }
    
    /**
     * Get nilai produk as a map for easier lookup
     * @return Map of maps containing nilai produk values
     */
    private Map<String, Map<String, Integer>> getNilaiProdukMap() {
        List<NilaiProduk> allNilaiProduk = nilaiProdukDAO.getAllNilaiProdukComplete();
        Map<String, Map<String, Integer>> nilaiProdukMap = new HashMap<>();
        
        for (NilaiProduk np : allNilaiProduk) {
            if (!nilaiProdukMap.containsKey(np.getIdProduk())) {
                nilaiProdukMap.put(np.getIdProduk(), new HashMap<>());
            }
            nilaiProdukMap.get(np.getIdProduk()).put(np.getIdKriteria(), np.getNilai());
        }
        
        return nilaiProdukMap;
    }
    
    /**
     * Validate that all products have values for all criteria
     * @param produkList List of products
     * @param kriteriaList List of criteria
     * @param nilaiProdukMap Map of nilai produk values
     * @return true if validation passes, false otherwise
     */
    private boolean validateNilaiProduk(List<Produk> produkList, List<Kriteria> kriteriaList, 
                                      Map<String, Map<String, Integer>> nilaiProdukMap) {
        for (Produk produk : produkList) {
            if (!nilaiProdukMap.containsKey(produk.getIdProduk())) {
                LOGGER.log(Level.WARNING, "Product {0} has no nilai produk values", produk.getIdProduk());
                return false;
            }
            
            Map<String, Integer> produkValues = nilaiProdukMap.get(produk.getIdProduk());
            
            for (Kriteria kriteria : kriteriaList) {
                if (!produkValues.containsKey(kriteria.getIdKriteria())) {
                    LOGGER.log(Level.WARNING, "Product {0} has no value for criteria {1}", 
                            new Object[]{produk.getIdProduk(), kriteria.getIdKriteria()});
                    return false;
                }
            }
        }
        
        return true;
    }
    
    /**
     * Calculate normalization matrix
     * @param produkList List of products
     * @param kriteriaList List of criteria
     * @param nilaiProdukMap Map of nilai produk values
     * @return Map of maps containing normalized values
     */
    private Map<String, Map<String, Double>> normalizationMatrix(List<Produk> produkList, List<Kriteria> kriteriaList, 
                                                             Map<String, Map<String, Integer>> nilaiProdukMap) {
        Map<String, Map<String, Double>> normalizedValues = new HashMap<>();
        
        // Initialize normalized values map
        for (Produk produk : produkList) {
            normalizedValues.put(produk.getIdProduk(), new HashMap<>());
        }
        
        // For each kriteria, calculate normalization values
        for (Kriteria kriteria : kriteriaList) {
            String idKriteria = kriteria.getIdKriteria();
            String atribut = kriteria.getAtribut();
            
            // Find max/min value for this kriteria
            int maxVal = Integer.MIN_VALUE;
            int minVal = Integer.MAX_VALUE;
            
            for (Produk produk : produkList) {
                int nilai = nilaiProdukMap.get(produk.getIdProduk()).get(idKriteria);
                if (nilai > maxVal) maxVal = nilai;
                if (nilai < minVal) minVal = nilai;
            }
            
            // Calculate normalized values for each product
            for (Produk produk : produkList) {
                String idProduk = produk.getIdProduk();
                int nilai = nilaiProdukMap.get(idProduk).get(idKriteria);
                double normalizedValue;
                
                if (atribut.equalsIgnoreCase("Benefit")) {
                    // For benefit attributes: X/Xmax
                    normalizedValue = (double) nilai / maxVal;
                } else {
                    // For cost attributes: Xmin/X
                    normalizedValue = (double) minVal / nilai;
                }
                
                normalizedValues.get(idProduk).put(idKriteria, normalizedValue);
            }
        }
        
        return normalizedValues;
    }
    
    /**
     * Calculate final values and rank products
     * @param produkList List of products
     * @param kriteriaList List of criteria
     * @param normalizedValues Map of normalized values
     * @param userId ID of the user performing the calculation
     * @return List of HasilSaw objects sorted by ranking
     */
    private List<HasilSaw> calculateFinalValues(List<Produk> produkList, List<Kriteria> kriteriaList, 
                                             Map<String, Map<String, Double>> normalizedValues, int userId) {
        List<HasilSaw> hasilList = new ArrayList<>();
        
        // Calculate final values for each product
        for (Produk produk : produkList) {
            String idProduk = produk.getIdProduk();
            double nilaiAkhir = 0;
            
            // Sum of (normalized value * weight) for each criteria
            for (Kriteria kriteria : kriteriaList) {
                String idKriteria = kriteria.getIdKriteria();
                double bobot = kriteria.getBobot() / 100.0; // Convert percentage to decimal
                double normalizedValue = normalizedValues.get(idProduk).get(idKriteria);
                
                nilaiAkhir += (normalizedValue * bobot);
            }
            
            HasilSaw hasil = new HasilSaw();
            hasil.setIdProduk(idProduk);
            hasil.setNilaiAkhir(nilaiAkhir);
            hasil.setCalculatedBy(userId);
            hasil.setNamaProduk(produk.getNamaProduk());  // Add product name for display
            
            hasilList.add(hasil);
        }
        
        // Sort by nilai akhir (descending)
        hasilList.sort((h1, h2) -> Double.compare(h2.getNilaiAkhir(), h1.getNilaiAkhir()));
        
        // Set rankings
        for (int i = 0; i < hasilList.size(); i++) {
            hasilList.get(i).setPeringkat(i + 1);
        }
        
        return hasilList;
    }
}
