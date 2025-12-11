import ModuleCard from "./moduleViews/ModuleCard.jsx";

// component for home view
const Home = ({ client }) => {
	/**
	 * This component contains the home view. The amount of modules seen should vary by role. 
	 * @param {Array} module - contains the module context. 
	 */

	const modules = client.getMyModules();
	console.log(modules);

	return (
		<div className={"content"}>
			<h1>Your Modules</h1>
			<div
				style={{
					display: "flex",
					flexDirection: "row",
					justifyContent: "space-between",
					flexWrap: "wrap",
				}}
			>
				{modules.map((module) => (
					<ModuleCard key={module.code} client={client} />
				))}
			</div>
		</div>
	);
};

export default Home;
