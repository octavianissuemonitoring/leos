const path = require('path');

module.exports = {
  entry: {
    leosai: ['./build/client/leos-ai/index.js', './leos-ai/styles/leos-ai.scss'],
	  boot: ['./build/client/boot/index.js'],
  },
  mode: 'production',
  devtool: 'source-map',
  module: {
    rules: [
      {
        test: /\.scss$/,
        exclude: /node_modules/,
        type: "asset/resource",
        generator: {
          filename: "[name].css",
        },
        use: ["sass-loader"],
      },
    ],
  },
  output: {
    path: path.resolve(__dirname, 'dist'),
    filename: '[name].bundle.js',
    iife: false,
    globalObject: 'this'
  },
};