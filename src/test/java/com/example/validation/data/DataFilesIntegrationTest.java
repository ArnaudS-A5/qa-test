package com.example.validation.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.example.qa.data.DataFileException;
import com.example.qa.data.DataFileManager;
import com.example.qa.data.DataFiles;
import com.example.qa.data.DataRow;

class DataFilesIntegrationTest {
	@Test
	void tabularFilesPreserveHeadersAndValues(@TempDir Path directory) {
		for (DataFileManager data : List.of(DataFiles.csv(directory.resolve("jeu.csv")),
				DataFiles.excel(directory.resolve("jeu.xlsx")))) {
			String texte = "Été, \"Paris\"\nsuite";
			data.writeRows("Clients", List.of(Map.of("nom", texte), Map.of("id", "002")));
			var rows = data.readRows("Clients");
			assertEquals(List.of("nom", "id"), new ArrayList<>(rows.get(0).keySet()));
			assertEquals(Map.of("nom", texte, "id", ""), rows.get(0));
			assertEquals("", data.getValue(1, "nom"));
			assertEquals("002", data.getValue(1, "id"));
		}
	}

	@Test
	void ambiguousCsvCannotSilentlyUpdateTheFirstContract(@TempDir Path directory) throws IOException {
		Path file = directory.resolve("ContratTest.csv");
		String original = "ID;nom;num_contrat\n1;Martin;\n2;Dupont;000007\n";
		Files.writeString(file, original);
		var table = DataFiles.csv(file, ';');
		DataRow jdd = table.currentRow();
		assertThrows(DataFileException.class, () -> jdd.getValue("nom"));
		assertThrows(DataFileException.class, () -> jdd.setValue("num_contrat", "000042"));
		assertEquals(original, Files.readString(file));

		// Contrôle de compatibilité de l’API technique sur un fichier multiligne.
		table.setValue(0, "num_contrat", "000042");
		assertEquals("ID;nom;num_contrat\n1;Martin;000042\n2;Dupont;000007\n", Files.readString(file));
	}

	@Test
	void persistContractReferenceInExistingCsv(@TempDir Path directory) throws IOException {
		Path file = directory.resolve("ContratTest.csv");
		Files.writeString(file, "ID;nom;prenom;num_contrat;date_naissance\n"
				+ "1;Martin;Anne;;31/01/1990\n");
		DataRow jdd = DataFiles.csv(file, ';').currentRow();
		String lastName = jdd.getValue("nom");
		String firstName = jdd.getValue("prenom");
		assertEquals("Martin", lastName);
		assertEquals("Anne", firstName);

		String contractReference = "000042";
		jdd.setValue("num_contrat", contractReference);
		assertEquals(contractReference, jdd.getValue("num_contrat"));

		DataRow nextScenario = DataFiles.csv(file, ';').currentRow();
		assertEquals(contractReference, nextScenario.getValue("num_contrat"));
		assertEquals("31/01/1990", nextScenario.getValue("date_naissance"));
	}
}
