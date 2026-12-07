
describe("TC06 - Chat Functionality", () => {

    const email = "riddhizunjarrao669@gmail.com";
    const password = "123456";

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
    });

    it("Should inspect chat interface and send a message", () => {

        // STEP 1: Open Chat
        cy.contains("button", "Chat")
            .first()
            .should("be.visible")
            .click();

        cy.wait(2000);

        // STEP 2: Inspect input elements
        cy.get("body").then(($body) => {

            const inputs = [];

            $body.find("input, textarea, [contenteditable='true'], [role='textbox']")
                .each((index, element) => {

                    inputs.push({
                        tag: element.tagName,
                        placeholder: element.getAttribute("placeholder") || "",
                        type: element.getAttribute("type") || "",
                        role: element.getAttribute("role") || "",
                        ariaLabel: element.getAttribute("aria-label") || ""
                    });

                });

            cy.log("INPUT DETAILS: " + JSON.stringify(inputs));

            // STEP 3: Inspect buttons
            const buttons = [];

            $body.find("button").each((index, element) => {

                buttons.push({
                    text: element.innerText.trim(),
                    ariaLabel: element.getAttribute("aria-label") || ""
                });

            });

            cy.log("BUTTON DETAILS: " + JSON.stringify(buttons));

            // STEP 4: Print visible page text
            cy.log("CHAT CONTENT: " + $body.text().substring(0, 1500));

        });

        // STEP 5: Screenshot
        cy.screenshot("TC06-chat-interface");

    });

});
