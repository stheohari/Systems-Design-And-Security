class Module {
    constructor(key, name, module_lead, moderator) {
        this.key = key;
        this.name = name;
        this.module_lead = module_lead;
        this.moderator = moderator;
    }

    getTitle() {
        return `${this.key} - ${this.name}`;
    }

    getDescription() {
        return `Module Lead: ${this.module_lead}, Moderator: ${this.moderator}`;
    }

    getCode() {
        return this.key;
    }

    getModuleLeadId() {
        return this.module_lead;
    }

    getName() {
        return this.name;
    }

    getModeratorId() {
        return this.moderator;
    }

}

export default Module;