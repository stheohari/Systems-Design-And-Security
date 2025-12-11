import ModuleCard from "./moduleViews/ModuleCard.jsx";
import { useContext } from "react";
import { ModuleContext } from "./contexts/ModuleContext.jsx";

// component for home view
const Home = () => {
	/**
	 * This component contains the home view. The amount of modules seen should vary by role. 
	 * @param {Array} module - contains the module context. 
	 */
	const modules = useContext(ModuleContext);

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
				{modules.map(function (module) {
					return <ModuleCard key={module[0]} code={module[0]} />;
				})}
			</div>
		</div>
	);
};

export default Home;
