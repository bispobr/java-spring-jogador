package cadastro.jogadores.common.config.restTemplate;

import cadastro.jogadores.common.exception.CodinomeServiceUnavailableException;
import cadastro.jogadores.common.exception.InvalidListException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;


import java.util.*;
import javax.xml.parsers.DocumentBuilderFactory;

import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import java.io.ByteArrayInputStream;

@Component
public class CodinomeClienteExterno {

    private final RestTemplate rest = new RestTemplate();
    private final ObjectMapper mapper = new ObjectMapper();



    private String vingadoresUrl = "https://raw.githubusercontent.com/uolhost/test-backEnd-Java/master/referencias/vingadores.json";


    private String ligaUrl = "https://raw.githubusercontent.com/uolhost/test-backEnd-Java/master/referencias/liga_da_justica.xml";

    public List<String> buscaListaVingadores() {
        String body = rest.getForObject(vingadoresUrl, String.class);
        try {
            JsonNode root = mapper.readTree(body);
            JsonNode arr = root.path("vingadores");
            List<String> list = new ArrayList<>();
            if (arr.isArray()) {
                for (JsonNode node : arr) {
                    String cod = node.path("codinome").asText(null);
                    if (cod != null) list.add(cod.trim());
                }
            }
            return list;
        } catch (ResourceAccessException ex) {

            throw new CodinomeServiceUnavailableException("Tempo limite excedido ao consultar a lista dos Vingadores.");
        }catch (Exception ex) {

            throw new CodinomeServiceUnavailableException("Erro ao ler lista dos Vingadores.");

        }
    }

    public List<String> buscaListaLigaDaJustica() {
        String body = rest.getForObject(ligaUrl, String.class);
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(new ByteArrayInputStream(body.getBytes("UTF-8")));
            NodeList nodes = doc.getElementsByTagName("codinome");
            List<String> list = new ArrayList<>();
            for (int i=0;i<nodes.getLength();i++){
                String cod = nodes.item(i).getTextContent();
                if (cod != null) list.add(cod.trim());
            }
            return list;
        } catch (ResourceAccessException ex) {

            throw new CodinomeServiceUnavailableException("Tempo limite excedido ao consultar a lista dos Vingadores.");
        }catch (Exception ex) {

            throw new CodinomeServiceUnavailableException("Erro ao ler lista dos Vingadores.");

        }
    }


    public List<String> BuscaPorGrupo(String source) {
        if ("VINGADORES".equalsIgnoreCase(source)) return buscaListaVingadores();
        if ("LIGA_DA_JUSTICA".equalsIgnoreCase(source)) return buscaListaLigaDaJustica();
        throw new InvalidListException("Fonte desconhecida: " + source);
    }
}
