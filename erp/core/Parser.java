package erp.core;

import java.io.IOException;
import java.io.StreamTokenizer;
import java.io.FileReader;
import java.io.BufferedReader;
import java.io.Reader;

import java.util.Collection;
import java.util.ArrayList;
import java.util.List;

import erp.core.exception.*;
// add more importes if needed

/** Parses the textual import format and delegates registrations to an ERP manager. */
class Parser {
     
     private ErpManager _manager;
     
     /**
      * Creates a parser connected to an ERP manager.
      *
      * @param manager manager that receives parsed entities
      */
     Parser(ErpManager manager) {
          _manager = manager;
     }
     
     /**
      * Parses every line in an import file.
      *
      * @param fileName file to read
      * @throws IOException if the file cannot be read
      * @throws UnrecognizedEntryException if a line has an unsupported format
      */
     void parseFile(String fileName) throws IOException, UnrecognizedEntryException {
          try (BufferedReader in = new BufferedReader(new FileReader(fileName))) {
               String line;
               
               while ((line = in.readLine()) != null)
                    parseLine(line);
          }
     }
     
     private void parseLine(String line) throws UnrecognizedEntryException {
          if (line.trim().isEmpty())
               return;
          
          String[] components = line.split(":");
          
          try {
               switch(components[0]) {
                    case "COMPANY":
                         parseCompany(components, line);
                         break;
                    case "IMPORTED":
                         parseImported(components, line);
                         break;
                    case "NATIONAL":
                         parseNational(components, line);
                         break;
                    case "CLIENT":
                         parseClient(components, line);
                         break;
                    case "SUPPLY":
                         parseSupply(components, line);
                         break;
                    case "RATE":
                         parseRate(components, line);
                         break;
                    default:
                         throw new UnrecognizedEntryException("Entrada inválida: " + line);
               }
          } catch (DuplicateClientException | 
          UnknownCategoryException | NumberFormatException 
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
     
     // CLIENT:nome:email
     // IMPLEMENT MORE EXCEPTIONS ---
     private void parseClient(String[] components, String line) 
     throws UnrecognizedEntryException, DuplicateClientException {
          checkCorrectNumberOfFields(components, 3, line);
          _manager.registerClient(components[1], components[2]);
     }
     
     // SUPPLY:idEmpresa:idProduto:unidades:factor 
     // IMPLEMENT MORE EXCEPTIONS ---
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
     
     // RATE:modalidade:custo:dias;
     // IMPLEMENT MORE EXCEPTIONS
     private void parseRate(String[] components, String line) 
     throws UnrecognizedEntryException {
          checkCorrectNumberOfFields(components, 4, line);
          int cost = Integer.valueOf(components[2]);
          int days = Integer.valueOf(components[3]);
          //_manager.registerShippingRate(components[1], cost, days);
     }
     
}
