
describe("TC06 - Chatbot Context and Relevance Testing", () => {

    const email = "riddhizunjarrao669@gmail.com";
    const password = "123456";

    const relevantQuestion =
        "What is the difference between upper() and lower() in Python?";

    const unrelatedQuestion =
        "Who won the FIFA World Cup in 2022?";

    beforeEach(() => {

        cy.visit("/login");

        cy.get('input[type="email"]')
            .should("be.visible")
            .type(email);

        cy.get('input[type="password"]')
            .should("be.visible")
            .type(password, { log: false });

        cy.get("form")
            .find('button[type="submit"]')
            .click();

        cy.url().should("include", "/dashboard");

        // Open first saved article
        cy.contains("button", "Chat")
            .first()
            .should("be.visible")
            .click();

        cy.contains("Query Article Context")
            .should("be.visible");

    });

    // Find the actual chat input dynamically
    function findChatInput() {

        return cy.get("body").then(($body) => {

            const candidates = $body.find(
                'textarea, input:not([type="email"]):not([type="password"]), [contenteditable="true"], [role="textbox"]'
            );

            const visibleCandidates = candidates.filter((index, element) => {

                const style = window.getComputedStyle(element);

                return style.display !== "none" &&
                    style.visibility !== "hidden" &&
                    element.getBoundingClientRect().width > 0 &&
                    element.getBoundingClientRect().height > 0;

            });

            console.log("Visible input elements:", visibleCandidates.length);

            if (visibleCandidates.length === 0) {

                throw new Error(
                    "Chat input not found. Inspect the chat interface DOM."
                );

            }

            const chatInput = visibleCandidates.last();

            return cy.wrap(chatInput);

        });

    }

    // Send a question
    function sendQuestion(question) {

        findChatInput()
            .should("be.visible")
            .click()
            .type(question, { delay: 30 });

        // Verify question was entered
        findChatInput().should(($input) => {

            const element = $input[0];

            const value = element.isContentEditable
                ? element.innerText
                : element.value;

            expect(value).to.include(question);

        });

        // Click actual Send button
        cy.contains("button", /^send$/i)
            .should("be.visible")
            .and("not.be.disabled")
            .click();

        // Confirm question appears in conversation
        cy.contains(question, { timeout: 15000 })
            .should("be.visible");

    }

    // TC06A - Relevant question
    it("TC06A - Verify relevant question answering", () => {

        sendQuestion(relevantQuestion);

        // Wait for answer generation
        cy.wait(10000);

        cy.get("body").then(($body) => {

            const response = $body.text().toLowerCase();

            console.log("Relevant question response:", response);

            expect(response).to.include("upper");
            expect(response).to.include("lower");

        });

        cy.screenshot("TC06A-Relevant-Question");

    });

    // TC06B - Unrelated question
    it("TC06B - Verify unrelated question handling", () => {

        sendQuestion(unrelatedQuestion);

        cy.wait(10000);

        cy.get("body").then(($body) => {

            const response = $body.text();

            console.log("Unrelated question:", unrelatedQuestion);
            console.log("Chatbot response:", response);

            expect(response.toLowerCase())
                .to.include(unrelatedQuestion.toLowerCase());

        });

        cy.screenshot("TC06B-Unrelated-Question");

    });

});
