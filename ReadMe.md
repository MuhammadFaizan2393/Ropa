# myROPA - Playwright BDD Framework using Java

## About the Framework

This framework is designed for automated testing using a Behavior-Driven Development (BDD) approach with the Playwright tool. BDD focuses on collaboration between developers, testers, and non-technical stakeholders to ensure that software development is aligned with business goals.

## Features

- **BDD Integration:** Utilizes the Gherkin syntax for writing feature files, making it easy to express behavior in a natural language format that can be understood by non-technical team members.

- **Playwright Tool:** Leverages Playwright, a powerful open-source automation tool for web browsers, to perform end-to-end testing and ensure the application functions as expected.

## Getting Started

### Prerequisites

- Java Development Kit (JDK) installed on your machine.
- Maven build tool installed.
- Playwright for Java dependencies added to your Maven project. Include the necessary dependencies in your `pom.xml` file.

### Installation

1. Clone the repository: `git clone azureDevops.link`
2. Build the project: `mvn clean install`

### Running Tests

Execute the following command to run the tests:

```bash
mvn test
```

This command will execute the BDD scenarios defined in the `src/test/resources` directory using Playwright for Java.

## Folder Structure

- **src/test/resources:** Contains Gherkin syntax files defining behavior scenarios.
- **src/test/java:** Houses the step definitions written in Java that map Gherkin steps to executable code.
- **src/main/java:** Java classes for configuration and utility functions related to Playwright.
- **pom.xml:** Maven configuration file with project dependencies and settings.
  Working folder structure :
```
src
 |-- test
       |-- java
             |-- stepdefinitions
                   |-- steps.java (individual steps are captured)
			 |-- runner	   
                   |-- TestRunner.java
			 |-- pages
                   |-- <all pages>.java 	 
       |-- resources
             |-- features
                    |-- .feature (feature files)
  |-- pom.xml                  
```

## Contributing

Contributions to the development of this framework are welcome! Feel free to open issues or submit pull requests. Your feedback and contributions are highly appreciated!

## License

This project is licensed under the [myROPA License](LICENSE).

## Acknowledgments

- Thanks to the Playwright community for providing an excellent automation tool.
- Inspired by the principles of Behavior-Driven Development (BDD).

Please adapt the instructions, folder structure, and dependencies according to the specifics of your Java-based Playwright BDD framework.

Main maven dependencies
```xml
      <dependency>
          <groupId>com.microsoft.playwright</groupId>
          <artifactId>playwright</artifactId>
          <version>1.9.0-alpha-0</version>
      </dependency>
      <dependency>
          <groupId>io.cucumber</groupId>
          <artifactId>cucumber-java</artifactId>
          <version>6.9.1</version>
      </dependency>
```

This Framework is using Cucumber and Page Object Model techniques to pass the Playwright `Page` to every class including stepdefinitions.

To execute the tests :
Go to Playwright-Java-Cucumber-main >> src >> test >> java >> runner >> TestRunner1 
Set the Tags, For e.g: @smoke @e2e
Run the TestRunner1 File 
Note : Please install the required maven dependencies. Please import the project as Maven project and then 
Add the required dependencies.

                                !!!!!!!!!!!!!!!!!Happy Testing!!!!!!!!!!!!

# myROPA.com

## Author
[Muhammad Faizan]
- [GitHub Profile](https://github.com/MuhammadFaizan2393)
- [LinkedIn Profile](https://www.linkedin.com/in/mfaizan2393/)

## Company
[BEDM Smart Technologies/BEDM Pvt Ltd]
- [Company Website](https://bedm.de/)
- [LinkedIn Profile](https://www.linkedin.com/company/bedm-pk/about/)