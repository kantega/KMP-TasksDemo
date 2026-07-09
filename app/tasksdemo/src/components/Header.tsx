import { Box, Flex, Heading } from "@chakra-ui/react";
import { Link } from "@tanstack/react-router";

export default function Header() {
	return (
		<Box
			as="header"
			borderBottomWidth="1px"
			borderColor="border"
			bg="bg.panel"
			position="sticky"
			top={0}
			zIndex="docked"
		>
			<Flex
				maxW="4xl"
				mx="auto"
				px={4}
				py={4}
				align="center"
				justify="space-between"
			>
				<Heading size="md">
					<Link to="/">Tasks Demo</Link>
				</Heading>
			</Flex>
		</Box>
	);
}
