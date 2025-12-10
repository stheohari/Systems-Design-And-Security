import React from "react";

export default function AboutUs() {
    /**
     * This page contains information on all the team members.
     * 
     * @param {Array} team - this list contains the names and emails of our group
     */
    const team = [
        {name: "Sipho Yawe", email: "sypzikusooka1@sheffield.ac.uk"},
        {name: "Sophie Thompson", email: "slthompson2@sheffield.ac.uk"},
        {name: "Saul Theohari", email: "stheohari@sheffield.ac.uk"},
        {name: "Gerard Labinoti", email: "glabinoti1@sheffield.ac.uk"},
        {name: "Maddie Buchanan", email: "mbuchanan2@sheffield.ac.uk"},
        {name: "Conrad Robinson", email: "crobinson6@sheffield.ac.uk"},
        {name: "Houda Nihal Derkaoui", email: "hderkaoui1@sheffield.ac.uk"},
    ];


    return (
        <div className={"content"}>
            <h1>About Us</h1>

            <div 
                className="card" 
                style={{
                    height: "auto", 
                    marginBottom: "1rem", 
                    padding: "1%", 
                    display: "flex",
                    flexDirection: "column"
                }}
            >
                <h2 className="card-title">Our App</h2>
                <div>
                    <br />
                    <p className="card-text">The purpose of our software is to provide the teaching support team at
                        the University of Sheffield with a tool to track the tasks involved in the various stages 
                        of assessment throughout their modules. This considers coursework, in-semester tests, and 
                        exams for students in various schools of the university.
                    </p>
                    <p className="card-text">Separate log-ins may be created for each module lead, checker, teaching 
                        support, admin team member, academic staff member, exams officer, and external examiner. 
                        Once a user has created their account using a unique username or email and password, they 
                        can track and complete all of their assigned tasks using the software.
                    </p>
                </div>
            </div>

            <div 
                className="card" 
                style={{
                    height: "auto", 
                    marginBottom: "1rem", 
                    padding: "1%", 
                    display: "flex",
                    flexDirection: "column"
                }}
            >
                <h2 className="card-title">Developers</h2>
                <br />
                <p className="card-text">Meet the team</p>

                <div 
                    className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6 px-4"
                >
                    {team.map((member, index) => (
                        // !bg-white hover:!bg-violet-800 ???
                        <div key={index} className="card p-4 text-center">
                            <img 
                                src="/imgs/team-member-icon-purple.png" 
                                alt="blank profile icon in University of Sheffield colours"
                                style={{
                                    width: "60px",
                                    margin: "0 auto"
                                }}
                            />

                            <h2>{member.name}</h2>
                            <h2>{member.email}</h2>
                        </div>
                    ))}
                </div>
            </div>
        </div>
    );
}
