package erp.core;

import java.io.IOException;
import java.io.FileReader;
import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

import erp.core.exception.DuplicateClientException;
import erp.core.exception.InvalidPriceMultiplierException;
import erp.core.exception.InvalidStockChangingException;
import erp.core.exception.InvalidStockCreatingException;
import erp.core.exception.UnknownCategoryException;
import erp.core.exception.UnknownCompanyByIdException;
import erp.core.exception.UnknownProductByIdException;
import erp.core.exception.UnrecognizedEntryException;

/** Parses the textual import format and delegates registrations to an ERP manager. */
class Parser {
     
     @FunctionalInterface
     private interface EntryParser {
          void parse(String[] components, String line)
          throws UnrecognizedEntryException, DuplicateClientException,
          UnknownCategoryException, InvalidPriceMultiplierException,
          InvalidStockChangingException, InvalidStockCreatingException,
          UnknownCompanyByIdException, UnknownProductByIdException;
     }

     private final ErpManager _manager;
     private final Map<String, EntryParser> _parsers = new HashMap<>();
     
     /**
      * Creates a parser connected to an ERP manager.
      *
      * @param manager manager that receives parsed entities
      */
     Parser(ErpManager manager) {
          _manager = manager;
          _parsers.put("COMPANY", this::parseCompany);
          _parsers.put("IMPORTED", this::parseImported);
          _parsers.put("NATIONAL", this::parseNational);
          _parsers.put("CLIENT", this::parseClient);
          _parsers.put("SUPPLY", this::parseSupply);
          _parsers.put("RATE", this::parseRate);
     }
     
     /**
      * Parses every line in an import file.
      *
      * @param fileName file to read
      * @throws IOException if the file cannot be read
      * @throws UnrecognizedEntryException if a line has an unsupported format
      */
     void parseFile(String fileName) throws IOException, UnrecognizedEntryException {
          try (BufferedReader in = new BufferedReader(
              new FileReader(fileName, StandardCharsets.UTF_8))) {
               String line;
               
               while ((line = in.readLine()) != null)
                    parseLine(line);
          }
     }
     
     private void parseLine(String line) throws UnrecognizedEntryException {
          if (line.trim().isEmpty())
               return;
          
          String[] components = line.split(":");
          
          EntryParser entryParser = _parsers.get(components[0]);
          if (entryParser == null)
               throw new UnrecognizedEntryException("Entrada inválida: " + line);

          try {
               entryParser.parse(components, line);
          } catch (DuplicateClientException |
          UnknownCategoryException | IllegalArgumentException
          | InvalidPriceMultiplierException | InvalidStockChangingException |
          InvalidStockCreatingException | UnknownCompanyByIdException
          | UnknownProductByIdException e) {
               throw new UnrecognizedEntryException(
                   "Erro a processar linha: " + line + " Erro = " + e.getMessage()
               );
          }
     }
     
     private void checkCorrectNumberOfFields(String[] components, int expectedSize, String line)
     throws UnrecognizedEntryException {
          if (components.length != expectedSize)
               throw new UnrecognizedEntryException("Número inválido de campos ("
               + components.length + ") na linha: " + line);
     }
     
     // COMPANY:nome
     private void parseCompany(String[] components, String line) 
     throws UnrecognizedEntryException {
          checkCorrectNumberOfFields(components, 2, line);
          _manager.registerCompany(components[1]);
     }
     
     // IMPORTED:nome:prec¸oBase:categoria:prazo:paisOrigem:taxa
     private void parseImported(String[] components, String line) 
     throws UnrecognizedEntryException, UnknownCategoryException {
          checkCorrectNumberOfFields(components, 7, line);
          int amount = Integer.valueOf(components[2]);
          int baseDeliveryTime = Integer.valueOf(components[4]);
          double tariff = Double.valueOf(components[6]);
          _manager.registerImportedProduct(components[1], amount, 
               baseDeliveryTime, components[3],
          components[5], tariff);
     }
     
     
     // NATIONAL:nome:prec¸oBase:categoria:prazo
     private void parseNational(String[] components, String line) 
     throws UnrecognizedEntryException, UnknownCategoryException {
          checkCorrectNumberOfFields(components, 5, line);
          int amount = Integer.valueOf(components[2]);
          int baseDeliveryTime = Integer.valueOf(components[4]);
          _manager.registerNationalProduct(components[1], 
               amount, baseDeliveryTime, components[3]);
     }
     
     private void parseClient(String[] components, String line) 
     throws UnrecognizedEntryException, DuplicateClientException {
          checkCorrectNumberOfFields(components, 3, line);
          _manager.registerClient(components[1], components[2]);
     }
     
     // SUPPLY:idEmpresa:idProduto:unidades:factor 
     private void parseSupply(String[] components, String line) 
     throws UnrecognizedEntryException, 
     InvalidPriceMultiplierException, InvalidStockChangingException, 
     InvalidStockCreatingException, UnknownCompanyByIdException,
     UnknownProductByIdException {
          checkCorrectNumberOfFields(components, 5, line);
          int companyId = Integer.valueOf(components[1]);
          int productId = Integer.valueOf(components[2]);
          int amount = Integer.valueOf(components[3]);
          double priceMultiplier = Double.valueOf(components[4]);
          _manager.updateStock(companyId, productId, amount, priceMultiplier);
     }
     
     // RATE:modalidade:custo:dias
     private void parseRate(String[] components, String line) 
     throws UnrecognizedEntryException {
          checkCorrectNumberOfFields(components, 4, line);
          String modality = components[1];
          int cost = Integer.parseInt(components[2]);
          int days = Integer.parseInt(components[3]);
          _manager.registerShippingRate(modality, cost, days);
     }
     
}
